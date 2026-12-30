package bt03.sender;

import bt03.common.NetUtil;
import bt03.common.PacketCodec;
import bt03.common.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.LockSupport;

/**
 * Chuong trinh gui tep qua multicast (BT03 - Nhom 02).
 * Cach chay: java -cp out bt03.sender.Sender <duong-dan-tep> <ten-card-mang> <goi-tren-giay> [so-vong]
 * so-vong = 0 hoac bo trong: phat mai den khi nhan Enter (hoac Ctrl+C).
 */
public class Sender {

    /** Chu ky phat lai FILE_INFO (ms). */
    public static final long FILE_INFO_INTERVAL_MS = 500;

    private final String fileName;
    private final byte[] fileBytes;
    private final byte[] sha256;
    private final int fileId;
    private final int totalChunks;
    private final byte[] fileInfoPacket;
    private final NetworkInterface nic;
    private final InetSocketAddress target;
    private final MulticastSocket socket;

    /** Hang doi khoi can phat bu, do NackReceiver day vao qua yeuCauPhatBu(). */
    private final Queue<Integer> resendQueue = new ConcurrentLinkedQueue<>();

    private volatile boolean running = true;
    private long sentDataPackets = 0;
    private long sentResendPackets = 0;
    private int completedRounds = 0;
    private FileInfoSender fileInfoSender;

    public Sender(String filePath, String nicName) throws Exception {
        Path path = Paths.get(filePath);
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Khong tim thay tep: " + filePath);
        }
        this.fileName = path.getFileName().toString();
        this.nic = NetUtil.findByName(nicName);
        byte[] bytes = Files.readAllBytes(path);
        if (bytes.length == 0) {
            throw new IllegalArgumentException("Tep rong: " + filePath);
        }
        this.fileBytes = bytes;
        long fileSize = bytes.length;
        this.totalChunks = (int) ((fileSize + Protocol.CHUNK_SIZE - 1) / Protocol.CHUNK_SIZE);
        this.sha256 = MessageDigest.getInstance("SHA-256").digest(bytes);
        this.fileId = (int) (System.currentTimeMillis() & 0x7FFFFFFFL);
        this.fileInfoPacket = PacketCodec.encodeFileInfo(fileId, fileSize, totalChunks,
                Protocol.CHUNK_SIZE, fileName, sha256);
        this.target = new InetSocketAddress(InetAddress.getByName(Protocol.GROUP_ADDR),
                Protocol.PORT_MULTICAST);
        this.socket = new MulticastSocket();
        this.socket.setNetworkInterface(nic);
        this.socket.setTimeToLive(Protocol.TTL);
    }

    /**
     * Nhan yeu cau phat bu tu NackReceiver. Goi nay an toan tu luong khac.
     * Bo qua neu ma tep khong khop; cat cac dai nam ngoai [0, totalChunks - 1].
     */
    public void yeuCauPhatBu(int fileIdNhan, int[][] ranges) {
        if (ranges == null || fileIdNhan != fileId) {
            return;
        }
        for (int[] r : ranges) {
            if (r == null || r.length < 2) {
                continue;
            }
            int from = Math.max(0, r[0]);
            int to = Math.min(totalChunks - 1, r[1]);
            for (int s = from; s <= to; s++) {
                resendQueue.offer(s);
            }
        }
    }

    /**
     * Phat tep theo vong (carousel) voi toc do packetsPerSecond goi/giay.
     * maxRounds > 0: dung sau khi gui xong maxRounds vong. maxRounds <= 0: phat mai den khi nhan Enter.
     */
    public void run(int packetsPerSecond, int maxRounds) throws IOException {
        if (packetsPerSecond <= 0) {
            throw new IllegalArgumentException("Toc do phai la so nguyen duong (goi/giay)");
        }
        long fileSize = fileBytes.length;
        System.out.println("=== Sender BT03 - Nhom 02 ===");
        System.out.println("Tep       : " + fileName + " (" + fileSize + " byte, " + totalChunks + " khoi)");
        System.out.println("SHA-256   : " + hex(sha256));
        System.out.println("Ma tep    : " + fileId);
        System.out.println("Card mang : " + nic.getName() + " - " + NetUtil.ipv4Of(nic));
        System.out.println("Multicast : " + Protocol.GROUP_ADDR + ":" + Protocol.PORT_MULTICAST
                + " (TTL " + Protocol.TTL + ", FILE_INFO moi " + FILE_INFO_INTERVAL_MS + " ms)");
        System.out.println("Toc do    : " + packetsPerSecond + " goi/giay");
        System.out.println(maxRounds > 0
                ? "So vong   : " + maxRounds
                : "Dung      : nhan Enter (hoac Ctrl+C)");
        if (fileSize < 20L * 1024 * 1024) {
            System.out.println("Chu y: tep nho hon 20 MB, de bai yeu cau tep thu >= 20 MB.");
        }

        fileInfoSender = new FileInfoSender(socket, fileInfoPacket, FILE_INFO_INTERVAL_MS);
        fileInfoSender.start();
        if (maxRounds <= 0) {
            startConsoleStop();
        }
        System.out.println("Bat dau phat...");

        long startNanos = System.nanoTime();
        long sentTotal = 0;
        int nextSeq = 0;       // khoi ke tiep cua vong carousel
        boolean roundEnded;

        while (running) {
            Integer resend = resendQueue.poll();
            boolean isResend = resend != null;
            int sendSeq;
            if (isResend) {
                sendSeq = resend;
            } else {
                sendSeq = nextSeq;
                nextSeq++;
            }
            roundEnded = !isResend && nextSeq >= totalChunks;
            if (roundEnded) {
                nextSeq = 0;
            }

            // Giu toc do deu: goi thu k phai duoc gui vao thoi diem start + k / pps.
            long dueNanos = startNanos + sentTotal * 1_000_000_000L / packetsPerSecond;
            long waitNanos = dueNanos - System.nanoTime();
            if (waitNanos > 0) {
                LockSupport.parkNanos(waitNanos);
            }

            byte[] packet = buildDataPacket(sendSeq);
            synchronized (socket) {
                socket.send(new DatagramPacket(packet, packet.length, target));
            }
            sentTotal++;
            if (isResend) {
                sentResendPackets++;
            } else {
                sentDataPackets++;
            }

            if (roundEnded) {
                completedRounds++;
                long elapsedMs = Math.max(1, (System.nanoTime() - startNanos) / 1_000_000L);
                System.out.println("Vong " + completedRounds + ": da gui " + sentDataPackets
                        + " goi DATA + " + sentResendPackets + " goi bu, "
                        + elapsedMs + " ms (" + (sentTotal * 1000L / elapsedMs) + " goi/giay)");
                if (maxRounds > 0 && completedRounds >= maxRounds) {
                    running = false;
                }
            }
        }

        running = false;
        fileInfoSender.stopSending();
        socket.close();
        long elapsedMs = Math.max(1, (System.nanoTime() - startNanos) / 1_000_000L);
        System.out.println("=== Ket thuc ===");
        System.out.println("Vong da gui      : " + completedRounds);
        System.out.println("Goi DATA         : " + sentDataPackets);
        System.out.println("Goi phat bu      : " + sentResendPackets);
        System.out.println("Goi FILE_INFO    : " + fileInfoSender.getSentCount());
        System.out.println("Thoi gian        : " + elapsedMs + " ms");
        System.out.println("Toc do trung binh: " + (sentTotal * 1000L / elapsedMs) + " goi/giay");
    }

    /** Dung khi nguoi dung nhan Enter o ban phim. */
    private void startConsoleStop() {
        Thread t = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line = br.readLine();
                if (line != null && running) {
                    System.out.println("Nhan Enter -> dung sau goi hien tai...");
                    running = false;
                }
            } catch (IOException e) {
                // Khong doc duoc ban phim: chay tiep cho den khi nguoi dung dung tien trinh.
            }
        }, "ConsoleStop");
        t.setDaemon(true);
        t.start();
    }

    private byte[] buildDataPacket(int seq) {
        int offset = seq * Protocol.CHUNK_SIZE;
        int len = Math.min(Protocol.CHUNK_SIZE, fileBytes.length - offset);
        return PacketCodec.encodeData(fileId, seq, totalChunks, fileBytes, offset, len);
    }

    public int getFileId() {
        return fileId;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Cach dung: Sender <duong-dan-tep> <ten-card-mang> <goi-tren-giay> [so-vong]");
            System.out.println("Vi du    : java -cp out bt03.sender.Sender data/mau25mb.bin \"ZeroTier One [xxxx]\" 2000 0");
            System.out.println("Xem ten card mang: java -cp out bt03.common.NetUtil");
            System.exit(1);
        }
        int packetsPerSecond;
        int maxRounds = 0;
        try {
            packetsPerSecond = Integer.parseInt(args[2]);
            if (args.length >= 4) {
                maxRounds = Integer.parseInt(args[3]);
            }
        } catch (NumberFormatException e) {
            System.out.println("LOI: goi-tren-giay va so-vong phai la so nguyen.");
            System.exit(1);
            return;
        }
        if (packetsPerSecond <= 0 || maxRounds < 0) {
            System.out.println("LOI: goi-tren-giay phai > 0 va so-vong phai >= 0.");
            System.exit(1);
            return;
        }
        try {
            new Sender(args[0], args[1]).run(packetsPerSecond, maxRounds);
        } catch (IllegalArgumentException e) {
            System.out.println("LOI: " + e.getMessage());
            System.exit(1);
        }
    }

    /** Doi mang byte thanh chuoi hex de in SHA-256. */
    public static String hex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b & 0xFF));
        }
        return sb.toString();
    }
}
