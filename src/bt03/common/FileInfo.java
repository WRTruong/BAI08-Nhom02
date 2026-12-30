package bt03.common;

/** Thong tin tep da tach tu goi FILE_INFO. Cac truong la du lieu chi doc. */
public final class FileInfo {
    public final int fileId;
    public final int totalChunks;
    public final long fileSize;
    public final int chunkSize;
    public final String fileName;
    public final byte[] sha256;

    public FileInfo(int fileId, int totalChunks, long fileSize, int chunkSize,
                    String fileName, byte[] sha256) {
        this.fileId = fileId;
        this.totalChunks = totalChunks;
        this.fileSize = fileSize;
        this.chunkSize = chunkSize;
        this.fileName = fileName;
        this.sha256 = sha256;
    }

    @Override
    public String toString() {
        return "FileInfo{fileId=" + fileId + ", fileName=" + fileName + ", fileSize=" + fileSize
                + ", totalChunks=" + totalChunks + ", chunkSize=" + chunkSize + "}";
    }
}
