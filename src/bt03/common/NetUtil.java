package bt03.common;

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

    /** Tim card theo ten, vi du "eth0" hoac "ZeroTier One [xxxx]". */
    public static NetworkInterface findByName(String name) throws SocketException {
        // TODO (Truong): khop ten hoac display name, bao loi ro rang neu khong tim thay
        throw new UnsupportedOperationException("TODO: findByName");
    }

    /** In ten + dia chi IPv4 cua card de nguoi dung chon. */
    public static void printInterfaces() throws SocketException {
        // TODO (Truong)
        throw new UnsupportedOperationException("TODO: printInterfaces");
    }
}
