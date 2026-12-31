package bt03.receiver;

import bt03.common.PacketCodec;
import bt03.common.Protocol;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.ThreadLocalRandom;

/** Gui NACK (unicast toi may gui, cong 5021) sau thoi gian cho ngau nhien. */
public class NackSender {

    private final int nackPort;

    public NackSender(int nackPort) {
        this.nackPort = nackPort;
    }

    /** Gui danh sach dai khoi thieu. Cho ngau nhien truoc khi gui de tranh dong goi cung luc. */
    public void guiNack(int fileId, int[][] ranges, String senderHost) {
         if (senderHost == null || senderHost.trim().isEmpty()) {
            System.err.println("Khong the gui NACK: chua co IP may Sender.");
            return;
        }

        if (ranges == null || ranges.length == 0) {
            return;
        }

        try {
            // Cho ngau nhien 20-100 ms de tranh cac Receiver gui cung luc.
            Thread.sleep(ThreadLocalRandom.current().nextLong(20, 101));

            byte[] data = PacketCodec.encodeNack(fileId, ranges);
            InetAddress address = InetAddress.getByName(senderHost);

            try (DatagramSocket socket = new DatagramSocket()) {
                DatagramPacket packet = new DatagramPacket(
                        data, data.length, address, nackPort
                );
                socket.send(packet);
            }

            System.out.println("Da gui NACK den " + senderHost + ":" + nackPort
                    + ", fileId=" + fileId + ", so dai=" + ranges.length);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Luong gui NACK bi ngat.");
        } catch (Exception e) {
            System.err.println("Loi gui NACK: " + e.getMessage());
        }
    }
}
