# PROTOCOL.md – Giao thức BT03 (Nhóm 02)

> Trạng thái: **bản nháp 1** – nhóm chốt lại trước khi viết code (mục 1.2 báo cáo).
> Người phụ trách: Nguyễn Văn Trưởng.

## 1. Tham số nhóm

| Tham số | Giá trị |
|---|---|
| Định danh gói | `M021` (4 byte ASCII: M + 02 + phiên bản 1) |
| Địa chỉ multicast | `239.255.2.1` |
| Cổng multicast | 5020 |
| Cổng unicast (NACK) | 5021 |
| TTL | 1 |
| Kích thước khối dữ liệu | 1024 byte |
| Thứ tự byte | Big-endian (`ByteBuffer`) |

## 2. Kiểu gói tin

Mọi gói bắt đầu bằng 4 byte `M021` + 1 byte loại gói. Gói sai định danh bị loại và ghi log.

| Loại | Tên | Hướng gửi |
|---|---|---|
| 1 | FILE_INFO | Multicast (lặp định kỳ) |
| 2 | DATA | Multicast (phát theo vòng) |
| 3 | NACK | Unicast từ máy nhận tới máy gửi |

## 3. Định dạng gói

### 3.1. FILE_INFO (multicast, lặp định kỳ)

| Trường | Số byte | Kiểu | Ý nghĩa |
|---|---|---|---|
| Định danh | 4 | ASCII | `M021` |
| Loại gói | 1 | byte | 1 |
| Mã tệp | 4 | int | Mã phiên truyền tệp |
| Tổng số khối | 4 | int | Lấy từ kích thước tệp / 1024 |
| Kích thước tệp | 8 | long | Số byte |
| Kích thước khối | 4 | int | 1024 |
| Độ dài tên tệp | 2 | short | Số byte của tên tệp (UTF-8) |
| Tên tệp | n | UTF-8 | Tên tệp |
| SHA-256 | 32 | byte | Mã băm của toàn bộ tệp |

### 3.2. DATA (multicast)

| Trường | Số byte | Kiểu | Ý nghĩa |
|---|---|---|---|
| Định danh | 4 | ASCII | `M021` |
| Loại gói | 1 | byte | 2 |
| Mã tệp | 4 | int | Mã phiên truyền tệp |
| Số thứ tự khối | 4 | int | Bắt đầu từ 0 |
| Tổng số khối | 4 | int | Để máy vào muộn biết tổng số khối |
| Độ dài dữ liệu | 2 | short | `<= 1024` |
| Dữ liệu | n | byte | Nội dung khối |

### 3.3. NACK (unicast, cổng 5021)

| Trường | Số byte | Kiểu | Ý nghĩa |
|---|---|---|---|
| Định danh | 4 | ASCII | `M021` |
| Loại gói | 1 | byte | 3 |
| Mã tệp | 4 | int | Mã phiên truyền tệp |
| Số dải | 2 | short | Số dải khối thiếu |
| Danh sách dải | 8 × số dải | int × 2 | Mỗi dải gồm `bắt đầu`, `kết thúc` (tính cả hai đầu) |

Ví dụ: thiếu khối 120 đến 135 → dải `(120, 135)`.

## 4. Luồng hoạt động

1. **Sender** mở tệp, tính SHA-256, chia khối 1024 byte, tạo mã tệp.
2. **Sender** phát FILE_INFO định kỳ (ví dụ mỗi 500 ms) và phát DATA theo vòng (carousel): khối 0 → N−1 rồi lặp lại, tốc độ cấu hình (gói/giây).
3. **Receiver** vào muộn: nhận FILE_INFO → biết tên, kích thước, tổng số khối, SHA-256 → bắt đầu nhận các khối từ vòng kế tiếp.
4. **Receiver** ghi mỗi khối vào đúng vị trí `seq × 1024` bằng `RandomAccessFile`; đánh dấu đã nhận; hiển thị % và số khối còn thiếu.
5. **Receiver** gửi NACK (dải khối thiếu) sau thời gian chờ ngẫu nhiên khi thiếu khối.
6. **Sender** gom NACK (ví dụ mỗi 200 ms), phát bù các khối được yêu cầu. NACK được ưu tiên hơn khối kế tiếp của vòng carousel.
7. **Receiver** đủ khối → kiểm SHA-256 → thông báo "OK" hoặc "SAI".

### 4.1. Giao tiếp giữa các module (đã có trong mã nguồn)

- `PacketCodec.encodeFileInfo/decodeFileInfo` trả về `FileInfo`.
- `PacketCodec.encodeData/decodeData` trả về `DataPacket`.
- `PacketCodec.encodeNack/decodeNack` trả về `NackPacket`.
- Mọi hàm `decode*` trả về `null` nếu gói sai định danh, sai loại hoặc sai độ dài; `PacketCodec.typeOf` trả về loại gói hoặc `-1`.
- `Sender.yeuCauPhatBu(fileId, ranges)`: `NackReceiver` (Nghi) gọi hàm này sau khi tách gói NACK để đưa khối vào hàng đợi phát bù.
- `FileInfoSender` phát ngay 1 gói rồi lặp mỗi 500 ms; dùng chung khóa `synchronized (socket)` với luồng phát DATA.

## 5. Cấu trúc mã nguồn (dự kiến)

| Thành phần | Vai trò |
|---|---|
| `bt03.common.Protocol` | Hằng số giao thức |
| `bt03.common.PacketCodec` | Đóng gói / tách gói |
| `bt03.common.NetUtil` | Liệt kê, chọn card mạng |
| `bt03.sender.Sender` | Chương trình gửi: chia khối, phát vòng |
| `bt03.sender.FileInfoSender` | Luồng phát FILE_INFO định kỳ |
| `bt03.sender.NackReceiver` | Luồng nhận NACK (unicast 5021) và phát bù |
| `bt03.receiver.Receiver` | Chương trình nhận: join nhóm, nhận gói |
| `bt03.receiver.FileAssembler` | Ghi khối, đếm khối thiếu, kiểm SHA-256 |
| `bt03.receiver.NackSender` | Gửi NACK |
| `bt03.tcp.TcpFileSender`, `TcpFileReceiver` | Phần so sánh multicast với TCP |

## 6. Việc cần chốt

- [ ] Tên card mạng trên 4 máy (xem bằng `java -cp out bt03.common.NetUtil`).
- [ ] Tên tệp kết quả trên máy nhận (ví dụ `<tên gốc>.part`).
- [ ] Thời gian chờ trước khi gửi NACK (dự kiến ngẫu nhiên 20–100 ms, Nghi).
- [x] Chu kỳ phát FILE_INFO: 500 ms.
- [ ] Thời gian gom NACK: dự kiến 200 ms (Nghi).
