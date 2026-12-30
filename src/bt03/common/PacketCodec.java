package bt03.common;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Dong goi va tach goi tin M021. Xem PROTOCOL.md muc 3.
 * Cac ham decode tra ve null neu goi khong hop le (sai dinh danh, sai loai, sai do dai).
 */
public final class PacketCodec {

    /** Do dai phan dau chung: dinh danh (4) + loai goi (1). */
    private static final int HEADER_LEN = Protocol.MAGIC_LEN + 1;
    /** FILE_INFO co dinh: header(5) + ma tep(4) + tong khoi(4) + kich thuoc(8) + khoi(4) + ten(2) + sha256(32). */
    private static final int FILE_INFO_FIXED_LEN = HEADER_LEN + 4 + 4 + 8 + 4 + 2 + Protocol.SHA256_LEN;
    /** DATA co dinh: header(5) + ma tep(4) + seq(4) + tong khoi(4) + do dai(2). */
    private static final int DATA_HEADER_LEN = HEADER_LEN + 4 + 4 + 4 + 2;
    /** NACK co dinh: header(5) + ma tep(4) + so dai(2). */
    private static final int NACK_HEADER_LEN = HEADER_LEN + 4 + 2;

    private PacketCodec() {
    }

    /** Goi FILE_INFO (multicast): M021 + loai(1) + ma tep(4) + tong khoi(4) + kich thuoc(8) + khoi(4) + ten(2+n) + sha256(32). */
    public static byte[] encodeFileInfo(int fileId, long fileSize, int totalChunks,
                                        int chunkSize, String fileName, byte[] sha256) {
        if (sha256 == null || sha256.length != Protocol.SHA256_LEN) {
            throw new IllegalArgumentException("SHA-256 phai co dung " + Protocol.SHA256_LEN + " byte");
        }
        byte[] nameBytes = (fileName == null ? "" : fileName).getBytes(StandardCharsets.UTF_8);
        if (nameBytes.length > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Ten tep qua dai (" + nameBytes.length + " byte)");
        }
        ByteBuffer bb = ByteBuffer.allocate(FILE_INFO_FIXED_LEN + nameBytes.length);
        putHeader(bb, Protocol.TYPE_FILE_INFO);
        bb.putInt(fileId);
        bb.putInt(totalChunks);
        bb.putLong(fileSize);
        bb.putInt(chunkSize);
        bb.putShort((short) nameBytes.length);
        bb.put(nameBytes);
        bb.put(sha256);
        return bb.array();
    }

    /** Goi DATA (multicast): M021 + loai(1) + ma tep(4) + seq(4) + tong khoi(4) + do dai(2) + du lieu(n). */
    public static byte[] encodeData(int fileId, int seq, int totalChunks, byte[] data, int length) {
        return encodeData(fileId, seq, totalChunks, data, 0, length);
    }

    /** Nhu tren, nhung lay du lieu tu vi tri offset trong mang data (tranh sao chep khoi). */
    public static byte[] encodeData(int fileId, int seq, int totalChunks,
                                    byte[] data, int offset, int length) {
        if (data == null || offset < 0 || length < 0 || length > Protocol.CHUNK_SIZE
                || offset + length > data.length) {
            throw new IllegalArgumentException("Du lieu khoi khong hop le (offset=" + offset
                    + ", length=" + length + ")");
        }
        ByteBuffer bb = ByteBuffer.allocate(DATA_HEADER_LEN + length);
        putHeader(bb, Protocol.TYPE_DATA);
        bb.putInt(fileId);
        bb.putInt(seq);
        bb.putInt(totalChunks);
        bb.putShort((short) length);
        bb.put(data, offset, length);
        return bb.array();
    }

    /** Goi NACK (unicast): M021 + loai(1) + ma tep(4) + so dai(2) + cac dai (start, end) moi dai 8 byte. */
    public static byte[] encodeNack(int fileId, int[][] ranges) {
        int count = (ranges == null) ? 0 : ranges.length;
        if (count > Short.MAX_VALUE) {
            throw new IllegalArgumentException("Qua nhieu dai khoi thieu (" + count + ")");
        }
        ByteBuffer bb = ByteBuffer.allocate(NACK_HEADER_LEN + 8 * count);
        putHeader(bb, Protocol.TYPE_NACK);
        bb.putInt(fileId);
        bb.putShort((short) count);
        for (int i = 0; i < count; i++) {
            int[] r = ranges[i];
            if (r == null || r.length < 2 || r[0] < 0 || r[1] < r[0]) {
                throw new IllegalArgumentException("Dai khoi thieu khong hop le tai vi tri " + i);
            }
            bb.putInt(r[0]);
            bb.putInt(r[1]);
        }
        return bb.array();
    }

    /** Kiem tra 4 byte dau co phai 'M021' khong. Goi sai dinh danh phai bi loai. */
    public static boolean hasValidMagic(byte[] buf, int offset) {
        if (buf == null || offset < 0 || offset + Protocol.MAGIC_LEN > buf.length) {
            return false;
        }
        for (int i = 0; i < Protocol.MAGIC_LEN; i++) {
            if (buf[offset + i] != Protocol.MAGIC.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Tra ve loai goi (1, 2, 3) neu dinh danh va loai hop le; tra ve -1 neu goi sai.
     * Dung de phan loai nhanh truoc khi decode.
     */
    public static int typeOf(byte[] buf, int length) {
        if (buf == null || length < HEADER_LEN || length > buf.length || !hasValidMagic(buf, 0)) {
            return -1;
        }
        int type = buf[Protocol.MAGIC_LEN] & 0xFF;
        if (type != Protocol.TYPE_FILE_INFO && type != Protocol.TYPE_DATA
                && type != Protocol.TYPE_NACK) {
            return -1;
        }
        return type;
    }

    /** Tach goi FILE_INFO. Tra ve null neu goi sai. */
    public static FileInfo decodeFileInfo(byte[] buf, int length) {
        if (buf == null || length < FILE_INFO_FIXED_LEN || length > buf.length) {
            return null;
        }
        if (!hasValidMagic(buf, 0) || buf[Protocol.MAGIC_LEN] != Protocol.TYPE_FILE_INFO) {
            return null;
        }
        ByteBuffer bb = ByteBuffer.wrap(buf, 0, length);
        bb.position(HEADER_LEN);
        int fileId = bb.getInt();
        int totalChunks = bb.getInt();
        long fileSize = bb.getLong();
        int chunkSize = bb.getInt();
        int nameLen = bb.getShort() & 0xFFFF;
        if (FILE_INFO_FIXED_LEN + nameLen != length) {
            return null;
        }
        if (fileId < 0 || totalChunks <= 0 || fileSize < 0 || chunkSize <= 0) {
            return null;
        }
        byte[] nameBytes = new byte[nameLen];
        bb.get(nameBytes);
        byte[] sha256 = new byte[Protocol.SHA256_LEN];
        bb.get(sha256);
        String fileName = new String(nameBytes, StandardCharsets.UTF_8);
        return new FileInfo(fileId, totalChunks, fileSize, chunkSize, fileName, sha256);
    }

    /** Tach goi DATA. Tra ve null neu goi sai. */
    public static DataPacket decodeData(byte[] buf, int length) {
        if (buf == null || length < DATA_HEADER_LEN || length > buf.length) {
            return null;
        }
        if (!hasValidMagic(buf, 0) || buf[Protocol.MAGIC_LEN] != Protocol.TYPE_DATA) {
            return null;
        }
        ByteBuffer bb = ByteBuffer.wrap(buf, 0, length);
        bb.position(HEADER_LEN);
        int fileId = bb.getInt();
        int seq = bb.getInt();
        int totalChunks = bb.getInt();
        int dataLen = bb.getShort() & 0xFFFF;
        if (dataLen > Protocol.CHUNK_SIZE || DATA_HEADER_LEN + dataLen != length) {
            return null;
        }
        if (fileId < 0 || totalChunks <= 0 || seq < 0 || seq >= totalChunks) {
            return null;
        }
        byte[] data = new byte[dataLen];
        bb.get(data);
        return new DataPacket(fileId, seq, totalChunks, data, dataLen);
    }

    /** Tach goi NACK. Tra ve null neu goi sai. */
    public static NackPacket decodeNack(byte[] buf, int length) {
        if (buf == null || length < NACK_HEADER_LEN || length > buf.length) {
            return null;
        }
        if (!hasValidMagic(buf, 0) || buf[Protocol.MAGIC_LEN] != Protocol.TYPE_NACK) {
            return null;
        }
        ByteBuffer bb = ByteBuffer.wrap(buf, 0, length);
        bb.position(HEADER_LEN);
        int fileId = bb.getInt();
        int count = bb.getShort() & 0xFFFF;
        if (NACK_HEADER_LEN + 8 * count != length) {
            return null;
        }
        int[][] ranges = new int[count][2];
        for (int i = 0; i < count; i++) {
            int start = bb.getInt();
            int end = bb.getInt();
            if (start < 0 || end < start) {
                return null;
            }
            ranges[i][0] = start;
            ranges[i][1] = end;
        }
        return new NackPacket(fileId, ranges);
    }

    /** Ghi 4 byte 'M021' va 1 byte loai goi vao dau ByteBuffer. */
    private static void putHeader(ByteBuffer bb, byte type) {
        bb.put(Protocol.MAGIC.getBytes(StandardCharsets.US_ASCII));
        bb.put(type);
    }
}
