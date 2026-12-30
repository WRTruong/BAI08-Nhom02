package bt03.common;

/** Goi DATA da tach: ma tep, so thu tu khoi, tong so khoi va du lieu khoi. */
public final class DataPacket {
    public final int fileId;
    public final int seq;
    public final int totalChunks;
    /** Mang du lieu dung do dai khoi (co the ngan hon 1024 o khoi cuoi). */
    public final byte[] data;
    public final int length;

    public DataPacket(int fileId, int seq, int totalChunks, byte[] data, int length) {
        this.fileId = fileId;
        this.seq = seq;
        this.totalChunks = totalChunks;
        this.data = data;
        this.length = length;
    }
}
