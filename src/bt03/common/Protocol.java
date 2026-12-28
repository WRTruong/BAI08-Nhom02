package bt03.common;

/** Hang so giao thuc BT03 - Nhom 02. Xem PROTOCOL.md. */
public final class Protocol {
    public static final String MAGIC = "M021";
    public static final int MAGIC_LEN = 4;

    public static final String GROUP_ADDR = "239.255.2.1";
    public static final int PORT_MULTICAST = 5020;
    public static final int PORT_NACK = 5021;
    public static final int TTL = 1;

    public static final int CHUNK_SIZE = 1024;
    public static final int SHA256_LEN = 32;

    public static final byte TYPE_FILE_INFO = 1;
    public static final byte TYPE_DATA = 2;
    public static final byte TYPE_NACK = 3;

    private Protocol() {
    }
}
