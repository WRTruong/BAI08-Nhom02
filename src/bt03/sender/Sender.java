package bt03.sender;

/**
 * Chuong trinh gui tep qua multicast (BT03 - Nhom 02).
 * Cach chay du kien: java -cp out bt03.sender.Sender <duong-dan-tep> <ten-card-mang> <goi-tren-giay>
 */
public class Sender {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.out.println("Cach dung: Sender <duong-dan-tep> <ten-card-mang> <goi-tren-giay>");
            return;
        }
        String filePath = args[0];
        String nicName = args[1];
        int packetsPerSecond = Integer.parseInt(args[2]);

        // TODO (Truong):
        // 1. Mo tep, kiem tra kich thuoc, tinh SHA-256, tinh totalChunks = ceil(size / 1024)
        // 2. Chon card mang, tao MulticastSocket, setNetworkInterface, setTimeToLive(1)
        // 3. Tao ma tep (fileId)
        // 4. Bat luong FileInfoSender (phat FILE_INFO dinh ky)
        // 5. Bat luong NackReceiver (nhan NACK unicast cong 5021)
        // 6. Vong lap carousel: gui khoi 0..totalChunks-1, lap lai, gioi han packetsPerSecond
        // 7. Nhan lenh dung (Enter) hoac so vong toi da, dong socket
        System.out.println("TODO: Sender chua duoc cai dat (tep=" + filePath
                + ", card=" + nicName + ", toc do=" + packetsPerSecond + " goi/giay)");
    }
}
