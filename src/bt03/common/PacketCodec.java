package bt03.common;

import java.nio.ByteBuffer;

/** Dong goi va tach goi tin M021. Xem PROTOCOL.md muc 3. */
public final class PacketCodec {

    private PacketCodec() {
    }

    /** Goi FILE_INFO (multicast): M021 + loai(1) + ma tep(4) + tong khoi(4) + kich thuoc(8) + khoi(4) + ten(2+n) + sha256(32). */
    public static byte[] encodeFileInfo(int fileId, long fileSize, int totalChunks,
                                        int chunkSize, String fileName, byte[] sha256) {
        // TODO (Truong): cap phat ByteBuffer, ghi dung thu tu truong, ghi 'M021' + TYPE_FILE_INFO
        throw new UnsupportedOperationException("TODO: encodeFileInfo");
    }

    /** Goi DATA (multicast): M021 + loai(1) + ma tep(4) + seq(4) + tong khoi(4) + do dai(2) + du lieu(n). */
    public static byte[] encodeData(int fileId, int seq, int totalChunks, byte[] data, int length) {
        // TODO (Truong)
        throw new UnsupportedOperationException("TODO: encodeData");
    }

    /** Goi NACK (unicast): M021 + loai(1) + ma tep(4) + so dai(2) + cac dai (start, end) moi dai 8 byte. */
    public static byte[] encodeNack(int fileId, int[][] ranges) {
        // TODO (Nghi)
        throw new UnsupportedOperationException("TODO: encodeNack");
    }

    /** Kiem tra 4 byte dau co phai 'M021' khong. Goi sai dinh danh phai bi loai. */
    public static boolean hasValidMagic(byte[] buf, int offset) {
        if (buf == null || offset + Protocol.MAGIC_LEN > buf.length) {
            return false;
        }
        for (int i = 0; i < Protocol.MAGIC_LEN; i++) {
            if (buf[offset + i] != Protocol.MAGIC.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /** Tach goi FILE_INFO thanh cac truong. TODO: tra ve doi tuong FileInfo. */
    public static void decodeFileInfo(byte[] buf, int length) {
        // TODO (Hoa + Truong)
        throw new UnsupportedOperationException("TODO: decodeFileInfo");
    }

    /** Tach goi DATA. TODO: tra ve (fileId, seq, totalChunks, data). */
    public static void decodeData(byte[] buf, int length) {
        // TODO (Hoa)
        throw new UnsupportedOperationException("TODO: decodeData");
    }

    /** Tach goi NACK. TODO: tra ve (fileId, danh sach dai). */
    public static void decodeNack(byte[] buf, int length) {
        // TODO (Truong)
        throw new UnsupportedOperationException("TODO: decodeNack");
    }

    /** Vi du dung ByteBuffer de tham khao cach ghi/ doc big-endian. */
    static ByteBuffer allocate(int size) {
        return ByteBuffer.allocate(size);
    }
}
