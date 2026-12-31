package bt03.tcp;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Gui tep bang TCP den tung may nhan (lan luot) de so sanh voi multicast.
 * Cach chay du kien: java -cp out bt03.tcp.TcpFileSender <tep> <cong> <ip1> [ip2 ...]
 */
public class TcpFileSender {

    private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Cach dung:");
            System.out.println("TcpFileSender <tep> <cong> <ip1> [ip2 ...]");
            System.out.println("Vi du:");
            System.out.println("java -cp out bt03.tcp.TcpFileSender "
                    + "data/mau25mb.bin 6000 192.168.1.10 192.168.1.11");
            return;
        }

        Path file = Paths.get(args[0]).toAbsolutePath();

        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Khong tim thay tep: " + file);
        }

        long fileSize = Files.size(file);
        String fileName = file.getFileName().toString();
        byte[] sha256 = calculateSha256(file);

        int port = Integer.parseInt(args[1]);
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Cong TCP khong hop le.");
        }

        List<String> expectedIps = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            expectedIps.add(InetAddress.getByName(args[i]).getHostAddress());
        }

        System.out.println("=== TCP FILE SENDER ===");
        System.out.println("Tep       : " + file);
        System.out.println("Kich thuoc: " + fileSize + " byte");
        System.out.println("SHA-256   : " + toHex(sha256));
        System.out.println("Cong      : " + port);
        System.out.println("So may nhan: " + expectedIps.size());

        boolean[] completed = new boolean[expectedIps.size()];

        try (ServerSocket server = new ServerSocket(port)) {
            server.setReuseAddress(true);

            System.out.println("Dang cho cac may nhan ket noi...");

            int successCount = 0;

            while (successCount < expectedIps.size()) {
                try (Socket client = server.accept()) {
                    client.setSoTimeout(60000);

                    String clientIp = client.getInetAddress().getHostAddress();
                    int receiverIndex = expectedIps.indexOf(clientIp);

                    if (receiverIndex < 0) {
                        System.out.println("Tu choi ket noi tu IP khong nam trong danh sach: "
                                + clientIp);
                        continue;
                    }

                    if (completed[receiverIndex]) {
                        System.out.println("May " + clientIp + " da nhan tep truoc do.");
                        continue;
                    }

                    System.out.println("\nDang gui tep den may: " + clientIp);

                    long startTime = System.nanoTime();

                    try (DataOutputStream out = new DataOutputStream(
                            new BufferedOutputStream(client.getOutputStream()))) {

                        // Gui thong tin tep.
                        out.writeLong(fileSize);
                        out.writeUTF(fileName);
                        out.write(sha256);

                        // Gui noi dung tep.
                        byte[] buffer = new byte[BUFFER_SIZE];

                        try (java.io.InputStream in = Files.newInputStream(file)) {
                            int bytesRead;
                            long sentBytes = 0;

                            while ((bytesRead = in.read(buffer)) != -1) {
                                out.write(buffer, 0, bytesRead);
                                sentBytes += bytesRead;
                            }

                            out.flush();

                            if (sentBytes != fileSize) {
                                throw new IOException("So byte gui khong khop kich thuoc tep.");
                            }
                        }
                    }

                    long elapsedNanos = System.nanoTime() - startTime;
                    double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
                    double speedMBps = fileSize / (1024.0 * 1024.0)
                            / Math.max(elapsedSeconds, 0.000001);

                    completed[receiverIndex] = true;
                    successCount++;

                    System.out.printf(
                            "Da gui thanh cong den %s | %.3f giay | %.2f MB/s%n",
                            clientIp, elapsedSeconds, speedMBps
                    );
                } catch (IOException e) {
                    System.err.println("Loi khi xu ly may nhan: " + e.getMessage());
                }
            }

            System.out.println("\nDa gui tep cho " + successCount
                    + "/" + expectedIps.size() + " may nhan.");
        }
    }

    private static byte[] calculateSha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (java.io.InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int count;

            while ((count = in.read(buffer)) != -1) {
                digest.update(buffer, 0, count);
            }
        }

        return digest.digest();
    }

    private static String toHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();

        for (byte b : bytes) {
            result.append(String.format("%02x", b & 0xFF));
        }

        return result.toString();
    }
}
