package bt03.receiver;

import bt03.common.DataPacket;
import bt03.common.FileInfo;
import bt03.common.NetUtil;
import bt03.common.PacketCodec;
import bt03.common.Protocol;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Chuong trinh nhan tep qua multicast (BT03 - Nhom 02).
 * Cach chay: java -cp out bt03.receiver.Receiver <ten-card-mang> <thu-muc-luu>
 */
public class Receiver {

    /** Kich thuoc dem nhan goi: du cho goi DATA lon nhat (header 19 + 1024). */
    private static final int RECV_BUF = 2048;

    private final NetworkInterface nic;
    private final Path outDir;
    private final InetAddress group;
    private final MulticastSocket socket;

    private FileAssembler assembler;
    private long receivedPackets = 0;
    private long badPackets = 0;
    private long ignoredPackets = 0;
    private long lastPrintMs = 0;
    private double lastPrintedPct = -1;
    private boolean joined = false;

    public Receiver(String nicName, String outDir) throws Exception {
        this.nic = NetUtil.findByName(nicName);
        this.outDir = Paths.get(outDir).toAbsolutePath();
        Files.createDirectories(this.outDir);
        this.group = InetAddress.getByName(Protocol.GROUP_ADDR);
        this.socket = new MulticastSocket(Protocol.PORT_MULTICAST);
        this.socket.setNetworkInterface(nic);
    }

    public void run() throws Exception {
        System.out.println("=== Receiver BT03 - Nhom 02 ===");
        System.out.println("Card mang : " + nic.getName() + " - " + NetUtil.ipv4Of(nic));
        System.out.println("Nhom      : " + Protocol.GROUP_ADDR + ":" + Protocol.PORT_MULTICAST);
        System.out.println("Thu muc   : " + outDir);

        try {
            socket.joinGroup(new InetSocketAddress(group, Protocol.PORT_MULTICAST), nic);
            joined = true;
            System.out.println("Da vao nhom multicast. Dang cho FILE_INFO...");

            byte[] buf = new byte[RECV_BUF];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);

            while (true) {
                packet.setLength(buf.length);
                socket.receive(packet);
                int len = packet.getLength();
                int type = PacketCodec.typeOf(buf, len);
                if (type == -1) {
                    badPackets++;
                    continue;
                }
                if (type == Protocol.TYPE_FILE_INFO) {
                    handleFileInfo(buf, len);
                } else if (type == Protocol.TYPE_DATA) {
                    if (handleData(buf, len)) {
                        break;
                    }
                } else {
                    // NACK la goi unicast, khong thuoc luong nhan multicast.
                    ignoredPackets++;
                }
            }
        } finally {
            closeQuietly();
        }
    }

    private void handleFileInfo(byte[] buf, int len) {
        FileInfo fi = PacketCodec.decodeFileInfo(buf, len);
        if (fi == null) {
            badPackets++;
            return;
        }
        if (assembler != null && assembler.getFileId() == fi.fileId) {
            return;
        }
        if (assembler != null) {
            // Tep moi hoac phien moi: dong tep cu, bat dau lai.
            System.out.println("Nhan FILE_INFO moi (ma tep " + fi.fileId + "), bat dau tep khac.");
            assembler.dong();
        }
        assembler = new FileAssembler(fi.fileId, fi.fileName, fi.fileSize,
                fi.totalChunks, fi.sha256, outDir);
        receivedPackets = 0;
        lastPrintMs = 0;
        lastPrintedPct = -1;
        System.out.println("FILE_INFO : " + fi.fileName + " | " + fi.fileSize + " byte | "
                + fi.totalChunks + " khoi | ma tep " + fi.fileId);
        System.out.println("Luu vao   : " + assembler.getOutPath());
    }

    /** Tra ve true khi da nhan du khoi va kiem tra xong SHA-256. */
    private boolean handleData(byte[] buf, int len) throws IOException {
        DataPacket dp = PacketCodec.decodeData(buf, len);
        if (dp == null) {
            badPackets++;
            return false;
        }
        if (assembler == null || assembler.getFileId() != dp.fileId) {
            // Chua biet FILE_INFO cua phien nay, hoac tep khac: bo qua.
            ignoredPackets++;
            return false;
        }
        if (dp.totalChunks != assembler.getTotalChunks()) {
            badPackets++;
            return false;
        }
        assembler.nhanKhoi(dp.seq, dp.data, dp.length);
        receivedPackets++;

        if (assembler.soKhoiThieu() == 0) {
            System.out.println();
            System.out.println("Da nhan du " + assembler.getTotalChunks() + " khoi.");
            boolean ok = assembler.kiemTraSha256();
            System.out.println("Kiem tra SHA-256: " + (ok ? "OK" : "SAI"));
            System.out.println("Tep ket qua     : " + assembler.getOutPath());
            return true;
        }

        long now = System.currentTimeMillis();
        double pct = assembler.phanTram();
        boolean pctChanged = ((int) pct) != ((int) lastPrintedPct);
        if (pctChanged || now - lastPrintMs >= 1000) {
            System.out.printf("Tien do: %6.2f%% | da nhan %d/%d khoi | thieu %d khoi%n",
                    pct, assembler.getTotalChunks() - assembler.soKhoiThieu(),
                    assembler.getTotalChunks(), assembler.soKhoiThieu());
            lastPrintedPct = pct;
            lastPrintMs = now;
        }
        return false;
    }

    private void closeQuietly() {
        try {
            if (joined) {
                socket.leaveGroup(new InetSocketAddress(group, Protocol.PORT_MULTICAST), nic);
            }
        } catch (IOException ignored) {
            // Bo qua loi khi roi nhom.
        }
        if (assembler != null) {
            assembler.dong();
        }
        socket.close();
        System.out.println("Goi nhan duoc: " + receivedPackets + " DATA, goi sai: " + badPackets
                + ", goi bo qua: " + ignoredPackets);
        System.out.println("=== Ket thuc ===");
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Cach dung: Receiver <ten-card-mang> <thu-muc-luu>");
            System.out.println("Xem ten card mang: java -cp out bt03.common.NetUtil");
            return;
        }
        try {
            new Receiver(args[0], args[1]).run();
        } catch (IllegalArgumentException e) {
            System.out.println("LOI: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("LOI: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
