package bt03.sender;

/** Luong nhan NACK (unicast cong 5021) va chuyen yeu cau phat bu cho Sender. */
public class NackReceiver extends Thread {

    private final int port;
    private volatile boolean running = true;

    public NackReceiver(int port) {
        this.port = port;
        setDaemon(true);
        setName("NackReceiver");
    }

    @Override
    public void run() {
        // TODO (Nghi):
        // 1. Mo DatagramSocket(port)
        // 2. Nhan goi, kiem tra M021 + TYPE_NACK
        // 3. Tach danh sach dai (start, end) va ma tep
        // 4. Dua vao danh sach yeu cau phat bu (gom NACK moi 200ms)
        throw new UnsupportedOperationException("TODO: NackReceiver.run");
    }

    public void stopReceiving() {
        running = false;
    }
}
