package bt03.receiver;

import java.io.RandomAccessFile;

/**
 * Ghi cac khoi nhan duoc vao dung vi tri trong tep, theodoi khoi thieu, kiem SHA-256.
 * Dung RandomAccessFile de may vao muon (tai 50%) van ghep dung khoi.
 */
public class FileAssembler {

    private final int fileId;
    private final String fileName;
    private final long fileSize;
    private final int totalChunks;
    private final byte[] expectedSha256;
    private final boolean[] received;
    private RandomAccessFile raf;
    private int receivedCount = 0;

    public FileAssembler(int fileId, String fileName, long fileSize,
                         int totalChunks, byte[] expectedSha256) {
        this.fileId = fileId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.totalChunks = totalChunks;
        this.expectedSha256 = expectedSha256;
        this.received = new boolean[totalChunks];
    }

    /** Ghi khoi seq vao vi tri seq * 1024. Bo qua neu da co. */
    public synchronized void nhanKhoi(int seq, byte[] data, int length) {
        // TODO (Hoa): mo RandomAccessFile neu chua mo, seek((long) seq * 1024), write(data, 0, length)
        //             danh dau received[seq], tang receivedCount
        throw new UnsupportedOperationException("TODO: nhanKhoi");
    }

    /** Tra ve danh sach dai khoi con thieu, vi du [[120, 135]]. */
    public synchronized int[][] layDaiKhoiThieu() {
        // TODO (Hoa): quet mang received, gom thanh cac dai lien tiep
        throw new UnsupportedOperationException("TODO: layDaiKhoiThieu");
    }

    public synchronized int soKhoiThieu() {
        return totalChunks - receivedCount;
    }

    public synchronized double phanTram() {
        return 100.0 * receivedCount / totalChunks;
    }

    /** Tinh SHA-256 cua tep da ghep va so sanh voi expectedSha256. */
    public synchronized boolean kiemTraSha256() {
        // TODO (Hoa): doc lai tep, MessageDigest SHA-256, so sanh 32 byte
        throw new UnsupportedOperationException("TODO: kiemTraSha256");
    }

    public void dong() {
        // TODO (Hoa): dong RandomAccessFile
    }

    public int getFileId() {
        return fileId;
    }

    public String getFileName() {
        return fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public int getTotalChunks() {
        return totalChunks;
    }
}
