package bt03.common;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Liet ke va chon card mang ho tro multicast. */
public final class NetUtil {

    private NetUtil() {
    }

    /** In cac card dang hoat dong, ho tro multicast, khong phai loopback. */
    public static List<NetworkInterface> listMulticastInterfaces() throws SocketException {
        List<NetworkInterface> result = new ArrayList<>();
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (ni.isUp() && ni.supportsMulticast() && !ni.isLoopback()) {
                result.add(ni);
            }
        }
        return result;
    }

    /**
     * Tim card theo ten (vi du "eth0") hoac ten hien thi (vi du "ZeroTier One [xxxx]").
     * Khong phan biet hoa thuong. Bao loi ro rang neu khong tim thay hoac card khong dung duoc.
     */
    public static NetworkInterface findByName(String name) throws SocketException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ten card mang khong duoc rong. Chay lenh sau de xem danh sach:\n"
                    + "  java -cp out bt03.common.NetUtil");
        }
        String want = name.trim();
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            boolean matchName = want.equalsIgnoreCase(ni.getName());
            boolean matchDisplay = ni.getDisplayName() != null && want.equalsIgnoreCase(ni.getDisplayName());
            if (!matchName && !matchDisplay) {
                continue;
            }
            if (!ni.isUp()) {
                throw new IllegalArgumentException("Card '" + want + "' dang tat (down).");
            }
            if (!ni.supportsMulticast()) {
                throw new IllegalArgumentException("Card '" + want + "' khong ho tro multicast.");
            }
            return ni;
        }
        throw new IllegalArgumentException("Khong tim thay card mang '" + want + "'. Cac card dang co: "
                + listNames());
    }

    /** In ten + dia chi IPv4 cua cac card ho tro multicast de nguoi dung chon. */
    public static void printInterfaces() throws SocketException {
        List<NetworkInterface> list = listMulticastInterfaces();
        System.out.println("Cac card mang ho tro multicast (dang hoat dong):");
        if (list.isEmpty()) {
            System.out.println("  (khong co card nao)");
            return;
        }
        for (NetworkInterface ni : list) {
            System.out.println("  ten      : " + ni.getName());
            System.out.println("    mo ta  : " + ni.getDisplayName());
            System.out.println("    IPv4   : " + ipv4Of(ni));
        }
    }

    /** Tra ve cac dia chi IPv4 cua card, cach nhau bang dau phay. */
    public static String ipv4Of(NetworkInterface ni) {
        List<String> addrs = new ArrayList<>();
        for (InetAddress a : Collections.list(ni.getInetAddresses())) {
            if (a instanceof Inet4Address) {
                addrs.add(a.getHostAddress());
            }
        }
        return addrs.isEmpty() ? "(khong co)" : String.join(", ", addrs);
    }

    /** Danh sach ten card dang co de bao loi. */
    private static String listNames() throws SocketException {
        List<String> names = new ArrayList<>();
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            String display = ni.getDisplayName();
            names.add(display == null || display.isEmpty() || display.equals(ni.getName())
                    ? ni.getName() : ni.getName() + " (" + display + ")");
        }
        return names.isEmpty() ? "(khong co)" : String.join("; ", names);
    }

    /** Chay: java -cp out bt03.common.NetUtil de xem ten card mang. */
    public static void main(String[] args) throws SocketException {
        printInterfaces();
    }
}
