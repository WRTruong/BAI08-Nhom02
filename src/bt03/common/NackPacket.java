package bt03.common;

/** Goi NACK da tach: ma tep va danh sach dai khoi thieu [bat dau, ket thuc]. */
public final class NackPacket {
    public final int fileId;
    public final int[][] ranges;

    public NackPacket(int fileId, int[][] ranges) {
        this.fileId = fileId;
        this.ranges = ranges;
    }
}
