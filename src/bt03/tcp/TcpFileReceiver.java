package bt03.tcp;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * Nhan tep qua TCP de so sanh voi multicast.
 * Cach chay du kien: java -cp out bt03.tcp.TcpFileReceiver <ip-may-gui> <cong> <thu-muc-luu>
 */
public class TcpFileReceiver {

     private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Cach dung:");
            System.out.println("TcpFileReceiver <ip-may-gui> <cong> <thu-muc-luu>");
            System.out.println("Vi du:");
            System.out.println("java -cp out bt03.tcp.TcpFileReceiver "
                    + "192.168.1.5 6000 data/received");
            return;
        }

        String senderIp = args[0];
        int port = Integer.parseInt(args[1]);
        Path outputDir = Paths.get(args[2]).toAbsolutePath();

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Cong TCP khong hop le.");
        }

        Files.createDirectories(outputDir);

        System.out.println("=== TCP FILE RECEIVER ===");
        System.out.println("Dang ket noi den " + senderIp + ":" + port);

        try (Socket socket = new Socket(senderIp, port)) {
            socket.setSoTimeout(60000);

            System.out.println("Da ket noi den Sender.");

            long startTime = System.nanoTime();

            try (DataInputStream in = new DataInputStream(
                    new BufferedInputStream(socket.getInputStream()))) {

                // Doc thong tin tep.
                long fileSize = in.readLong();
                String fileName = in.readUTF();

                byte[] expectedSha256 = new byte[32];
                in.readFully(expectedSha256);

                if (fileSize < 0) {
                    throw new IOException("Kich thuoc tep khong hop le.");
                }

                // Chi lay ten file, tranh ghi file ra ngoai thu muc dich.
                String safeFileName = Paths.get(fileName).getFileName().toString();

                if (safeFileName.isEmpty()
                        || safeFileName.equals(".")
                        || safeFileName.equals("..")) {
                    throw new IOException("Ten tep khong hop le.");
                }

                Path outputFile = outputDir.resolve(safeFileName);

                System.out.println("Ten tep   : " + safeFileName);
                System.out.println("Kich thuoc: " + fileSize + " byte");
                System.out.println("Dang nhan du lieu...");

                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] buffer = new byte[BUFFER_SIZE];

                long receivedBytes = 0;

                try (OutputStream out = new BufferedOutputStream(
                        Files.newOutputStream(outputFile))) {

                    while (receivedBytes < fileSize) {
                        int maxRead = (int) Math.min(
                                buffer.length, fileSize - receivedBytes
                        );

                        int bytesRead = in.read(buffer, 0, maxRead);

                        if (bytesRead == -1) {
                            throw new IOException(
                                    "Ket noi dong som. Da nhan "
                                            + receivedBytes + "/" + fileSize + " byte."
                            );
                        }

                        out.write(buffer, 0, bytesRead);
                        digest.update(buffer, 0, bytesRead);
                        receivedBytes += bytesRead;
                    }

                    out.flush();
                }

                long elapsedNanos = System.nanoTime() - startTime;
                double elapsedSeconds = elapsedNanos / 1_000_000_000.0;
                double speedMBps = fileSize / (1024.0 * 1024.0)
                        / Math.max(elapsedSeconds, 0.000001);

                byte[] actualSha256 = digest.digest();
                boolean valid = Arrays.equals(expectedSha256, actualSha256);

                System.out.println("\n=== KET QUA NHAN FILE ===");
                System.out.println("File da luu: " + outputFile);
                System.out.println("Da nhan   : " + receivedBytes + " byte");
                System.out.printf("Thoi gian : %.3f giay%n", elapsedSeconds);
                System.out.printf("Toc do    : %.2f MB/s%n", speedMBps);
                System.out.println("SHA-256 gui den : " + toHex(expectedSha256));
                System.out.println("SHA-256 nhan duoc: " + toHex(actualSha256));

                if (valid) {
                    System.out.println("KET QUA: SHA-256 KHOP - FILE TOAN VEN.");
                } else {
                    System.out.println("KET QUA: SHA-256 KHONG KHOP - FILE CO THE BI LOI.");
                }
            }
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();

        for (byte b : bytes) {
            result.append(String.format("%02x", b & 0xFF));
        }

        return result.toString();
    }
}
