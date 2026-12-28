package bt03.receiver;

import java.net.InetAddress;

/**
 * Chuong trinh nhan tep qua multicast (BT03 - Nhom 02).
 * Cach chay du kien: java -cp out bt03.receiver.Receiver <ten-card-mang> <thu-muc-luu> [toc-do-goi-giay]
 */
public class Receiver {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Cach dung: Receiver <ten-card-mang> <thu-muc-luu>");
            return;
        }
        String nicName = args[0];
        String outDir = args[1];

        // TODO (Hoa):
        // 1. Chon card mang, tao MulticastSocket(PORT_MULTICAST)
        // 2. joinGroup(new InetSocketAddress(InetAddress.getByName("239.255.2.1"), 5020), nif)
        // 3. Vong lap nhan goi, kiem tra M021, phan loai FILE_INFO / DATA
        // 4. FILE_INFO: tao FileAssembler (ten tep, tong khoi, sha256)
        // 5. DATA: FileAssembler.nhanKhoi(seq, data) -> hien thi % va so khoi thieu
        // 6. Du khoi: FileAssembler.kiemTraSha256() -> in ket qua
        // 7. leaveGroup + close khi ket thuc
        InetAddress group = InetAddress.getByName("239.255.2.1");
        System.out.println("TODO: Receiver chua duoc cai dat (card=" + nicName
                + ", thu muc=" + outDir + ", nhom=" + group.getHostAddress() + ")");
    }
}
