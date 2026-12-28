package bt03.sender;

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
        // TODO (Truong): moi intervalMs gui fileInfoPacket toi GROUP_ADDR:PORT_MULTICAST
        //                tang sentCount; thoat khi running = false
        throw new UnsupportedOperationException("TODO: FileInfoSender.run");
    }

    public void stopSending() {
        running = false;
    }

    public long getSentCount() {
        return sentCount;
    }
}
