# DEVLOG.md – Nhật ký phát triển Nhóm 02

Ghi mỗi lần commit hoặc mỗi mốc quan trọng: ngày, người, việc, kết quả, lỗi gặp phải.

| Ngày | Thành viên | Việc đã làm | Commit / nhánh | Kết quả, lỗi |
|---|---|---|---|---|
| 28/12/2026 | Trưởng | Tạo khung thư mục, `PROTOCOL.md`, `PHANCONG.md`, skeleton Java | `68c74f7` (nhánh `main`) | Xong khung sườn |
| 30/12/2026 | Trưởng | Viết `PacketCodec` (encode/decode FILE_INFO, DATA, NACK + `typeOf`), thêm `FileInfo`, `DataPacket`, `NackPacket`; hoàn thiện `NetUtil` (`findByName`, `printInterfaces`, `ipv4Of`, `main`); viết `FileInfoSender` và `Sender` (đọc tệp, SHA-256, carousel, giới hạn gói/giây, dừng bằng Enter hoặc số vòng, hàng đợi phát bù `yeuCauPhatBu`) | (chưa commit) | Biên dịch OK; kiểm thử tạm: codec 19/19 PASS, Sender → bộ nhận tạm cục bộ (Wi-Fi, 2000 gói/giây, 3 vòng, tệp 300 KB) nhận đủ 293/293 khối, SHA-256 khớp |
| 30/12/2026 | Hòa | Hoàn thiện `FileAssembler` (`nhanKhoi` ghi khối bằng `RandomAccessFile`, `layDaiKhoiThieu`, `kiemTraSha256`, `dong`, lưu `<tên>.part`) và `Receiver` (join nhóm multicast, nhận FILE_INFO/DATA, hiển thị %, kiểm SHA-256, rời nhóm); thêm tham số thư mục lưu vào `FileAssembler` | nhánh `hoa/receiver` | Biên dịch OK; kiểm thử cục bộ Sender → Receiver (card `wireless_32768`, 2000 gói/giây, 3 vòng, tệp 300 KB = 300 khối): nhận đủ 300/300 khối, SHA-256 OK, tệp `.part` trùng từng byte với tệp gốc |
|  |  |  |  |  |
