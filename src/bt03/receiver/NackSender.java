package bt03.receiver;

/** Gui NACK (unicast toi may gui, cong 5021) sau thoi gian cho ngau nhien. */
public class NackSender {

    private final int nackPort;

    public NackSender(int nackPort) {
        this.nackPort = nackPort;
    }

    /** Gui danh sach dai khoi thieu. Cho ngau nhien truoc khi gui de tranh dong goi cung luc. */
    public void guiNack(int fileId, int[][] ranges, String senderHost) {
        // TODO (Nghi): sleep ngau nhien 20-100ms, dong goi M021 + TYPE_NACK + fileId + ranges,
        //              gui DatagramSocket toi senderHost:5021
        throw new UnsupportedOperationException("TODO: guiNack");
    }
}
