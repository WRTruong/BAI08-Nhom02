package bt03.sender;

import bt03.common.Protocol;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

/** Luong phat goi FILE_INFO lap dinh ky (multicast). */
public class FileInfoSender extends Thread {

    private final MulticastSocket socket;
    private final byte[] fileInfoPacket;
    private final long intervalMs;
    private volatile boolean running = true;
    private long sentCount = 0;

    public FileInfoSender(MulticastSocket socket, byte[] fileInfoPacket, long intervalMs) {
        this.socket = socket;
        this.fileInfoPacket = fileInfoPacket;
        this.intervalMs = intervalMs;
        setDaemon(true);
        setName("FileInfoSender");
    }

    @Override
    public void run() {
        if (intervalMs <= 0) {
            System.out.println("[FILE_INFO] intervalMs phai > 0, dung phat FILE_INFO.");
            return;
        }
        DatagramPacket packet;
        try {
            InetAddress group = InetAddress.getByName(Protocol.GROUP_ADDR);
            packet = new DatagramPacket(fileInfoPacket, fileInfoPacket.length,
                    group, Protocol.PORT_MULTICAST);
        } catch (IOException e) {
            System.out.println("[FILE_INFO] Khong tao duoc goi: " + e.getMessage());
            return;
        }
        while (running) {
            long startMs = System.currentTimeMillis();
            try {
                // Dung chung khoa voi luong phat DATA trong Sender vi cung mot socket.
                synchronized (socket) {
                    socket.send(packet);
                }
                sentCount++;
            } catch (IOException e) {
                if (running) {
                    System.out.println("[FILE_INFO] Loi gui: " + e.getMessage());
                } else {
                    break;
                }
            }
            long waitMs = intervalMs - (System.currentTimeMillis() - startMs);
            if (waitMs > 0) {
                try {
                    Thread.sleep(waitMs);
                } catch (InterruptedException e) {
                    if (!running) {
                        break;
                    }
                }
            }
        }
    }

    public void stopSending() {
        running = false;
    }

    public long getSentCount() {
        return sentCount;
    }
}
