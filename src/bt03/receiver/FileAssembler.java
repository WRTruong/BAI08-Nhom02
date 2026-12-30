package bt03.receiver;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Ghi cac khoi nhan duoc vao dung vi tri trong tep, theo doi khoi thieu, kiem SHA-256.
 * Dung RandomAccessFile de may vao muon (tai 50%) van ghep dung khoi.
 */
public class FileAssembler {

    private final int fileId;
    private final String fileName;
    private final long fileSize;
    private final int totalChunks;
    private final byte[] expectedSha256;
    private final boolean[] received;
    private final Path outPath;
    private RandomAccessFile raf;
    private int receivedCount = 0;

    /**
     * @param outDir thu muc luu tep ket qua; tep duoc ghi thanh <ten-goc>.part.
     */
    public FileAssembler(int fileId, String fileName, long fileSize,
                         int totalChunks, byte[] expectedSha256, Path outDir) {
        this.fileId = fileId;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.totalChunks = totalChunks;
        this.expectedSha256 = expectedSha256;
        this.received = new boolean[totalChunks];
        this.outPath = outDir.resolve(safeName(fileName) + ".part");
    }

    /** Bo cac thanh phan duong dan, chi giu ten tep de tranh ghi ra ngoai thu muc luu. */
    private static String safeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "received.bin";
        }
        Path p = Paths.get(name).getFileName();
        String s = (p == null) ? "" : p.toString();
        s = s.replace('\0', '_');
        return s.isEmpty() ? "received.bin" : s;
    }

    /** Ghi khoi seq vao vi tri seq * 1024. Bo qua neu da co. */
    public synchronized void nhanKhoi(int seq, byte[] data, int length) throws IOException {
        if (seq < 0 || seq >= totalChunks) {
            throw new IllegalArgumentException("So thu tu khoi ngoai pham vi: " + seq);
        }
        if (data == null || length < 0 || length > data.length) {
            throw new IllegalArgumentException("Du lieu khoi khong hop le (length=" + length + ")");
        }
        if (received[seq]) {
            return;
        }
        if (raf == null) {
            raf = new RandomAccessFile(outPath.toFile(), "rw");
        }
        raf.seek((long) seq * bt03.common.Protocol.CHUNK_SIZE);
        raf.write(data, 0, length);
        received[seq] = true;
        receivedCount++;
    }

    /** Tra ve danh sach dai khoi con thieu, vi du [[120, 135]]. */
    public synchronized int[][] layDaiKhoiThieu() {
        List<int[]> ranges = new ArrayList<>();
        int i = 0;
        while (i < totalChunks) {
            if (received[i]) {
                i++;
                continue;
            }
            int start = i;
            while (i < totalChunks && !received[i]) {
                i++;
            }
            ranges.add(new int[]{start, i - 1});
        }
        return ranges.toArray(new int[0][]);
    }

    public synchronized int soKhoiThieu() {
        return totalChunks - receivedCount;
    }

    public synchronized double phanTram() {
        return 100.0 * receivedCount / totalChunks;
    }

    /** Tinh SHA-256 cua tep da ghep va so sanh voi expectedSha256. */
    public synchronized boolean kiemTraSha256() throws IOException {
        if (receivedCount < totalChunks) {
            return false;
        }
        if (raf == null) {
            return false;
        }
        long len = raf.length();
        if (len != fileSize) {
            return false;
        }
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException("Khong co thuat toan SHA-256", e);
        }
        raf.seek(0);
        byte[] buf = new byte[8192];
        long left = len;
        while (left > 0) {
            int r = raf.read(buf, 0, (int) Math.min(buf.length, left));
            if (r < 0) {
                break;
            }
            md.update(buf, 0, r);
            left -= r;
        }
        return MessageDigest.isEqual(md.digest(), expectedSha256);
    }

    public void dong() {
        if (raf != null) {
            try {
                raf.close();
            } catch (IOException ignored) {
                // Bo qua loi khi dong.
            }
            raf = null;
        }
    }

    /** Duong dan tep ket qua da ghi. */
    public Path getOutPath() {
        return outPath;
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
