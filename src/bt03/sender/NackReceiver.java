package bt03.sender;

import bt03.common.NackPacket;
import bt03.common.PacketCodec;
import bt03.common.Protocol;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

/** Luong nhan NACK (unicast cong 5021) va chuyen yeu cau phat bu cho Sender. */
public class NackReceiver extends Thread {

    private final int port;
    private volatile boolean running = true;

    public NackReceiver(int port) {
        this.port = port;
        setDaemon(true);
        setName("NackReceiver");
    }

    public void setSender(Sender sender) {
        this.sender = sender;

    @Override
    public void run() {
        / Danh sach cac dai khoi thieu nhan duoc.
        List<int[]> pendingRanges = new ArrayList<>();

        // Ma tep tuong ung voi cac NACK.
        int pendingFileId = -1;

        try (DatagramSocket socket = new DatagramSocket(port)) {

            // Cho toi da 200ms de gom cac goi NACK.
            socket.setSoTimeout(200);

            System.out.println("NackReceiver dang lang nghe tai cong " + port);

            while (running) {

                try {
                    byte[] buffer = new byte[65507];

                    DatagramPacket packet = new DatagramPacket(
                            buffer, buffer.length
                    );

                    // Nhan goi NACK.
                    socket.receive(packet);

                    int length = packet.getLength();

                    // Kiem tra dinh danh M021 va loai goi NACK.
                    int type = PacketCodec.typeOf(
                            packet.getData(), length
                    );

                    if (type != Protocol.TYPE_NACK) {
                        System.out.println("Bo qua goi tin khong phai NACK.");
                        continue;
                    }

                    // Tach goi NACK.
                    NackPacket nack = PacketCodec.decodeNack(
                            packet.getData(), length
                    );

                    if (nack == null) {
                        System.out.println("Goi NACK khong hop le.");
                        continue;
                    }

                    // Kiem tra ma tep.
                    if (sender != null && nack.fileId != sender.getFileId()) {
                        System.out.println("NACK sai ma tep, bo qua.");
                        continue;
                    }

                    // Neu ma tep thay doi thi xu ly danh sach cu truoc.
                    if (pendingFileId != -1 && pendingFileId != nack.fileId) {
                        guiYeuCauPhatBu(pendingFileId, pendingRanges);
                        pendingRanges.clear();
                    }

                    pendingFileId = nack.fileId;

                    // Them cac dai khoi thieu vao danh sach.
                    for (int[] range : nack.ranges) {

                        if (range == null || range.length < 2) {
                            continue;
                        }

                        int start = range[0];
                        int end = range[1];

                        if (start >= 0 && end >= start) {
                            pendingRanges.add(new int[]{start, end});
                        }
                    }

                    System.out.println(
                            "Nhan NACK tu "
                            + packet.getAddress().getHostAddress()
                            + ", fileId=" + nack.fileId
                            + ", so dai=" + nack.ranges.length
                    );

                } catch (SocketTimeoutException e) {

                    // Het 200ms, chuyen cac NACK da gom cho Sender.
                    if (!pendingRanges.isEmpty()) {
                        guiYeuCauPhatBu(pendingFileId, pendingRanges);

                        pendingRanges.clear();
                        pendingFileId = -1;
                    }

                } catch (SocketException e) {

                    if (running) {
                        System.err.println("Loi socket: " + e.getMessage());
                    }

                    break;

                } catch (IOException e) {

                    if (running) {
                        System.err.println("Loi nhan NACK: " + e.getMessage());
                    }
                }
            }

        } catch (SocketException e) {

            if (running) {
                System.err.println("Khong the mo cong NACK "
                        + port + ": " + e.getMessage());
            }

        } finally {

            // Xu ly cac NACK con lai khi dung luong.
            if (!pendingRanges.isEmpty()) {
                guiYeuCauPhatBu(pendingFileId, pendingRanges);
            }

            System.out.println("NackReceiver da dung.");
        }
    }

    /**
     * Chuyen cac dai khoi thieu cho Sender de phat bu.
     */
    private void guiYeuCauPhatBu(int fileId, List<int[]> ranges) {

        if (sender == null) {
            System.err.println("Chua gan Sender cho NackReceiver.");
            return;
        }

        if (ranges == null || ranges.isEmpty()) {
            return;
        }

        int[][] result = ranges.toArray(new int[ranges.size()][]);

        sender.yeuCauPhatBu(fileId, result);

        System.out.println("Da chuyen " + result.length
                + " dai khoi thieu cho Sender phat bu.");
    }

    public void stopReceiving() {
        running = false;
    }
}
