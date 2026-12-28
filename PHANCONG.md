# PHANCONG.md – Phân công Nhóm 02 (BT03)

Lớp 23DTHE4 – Nhóm 02. Tổng tỉ lệ đóng góp: 100%.

## 1. Thành viên và vai trò

| STT | Họ và tên | Vai trò | Module phụ trách | Tỉ lệ (%) |
|---|---|---|---|---|
| 01 | Nguyễn Văn Trưởng | Nhóm trưởng, thiết kế giao thức | `PROTOCOL.md`, `Protocol`, `PacketCodec`, `Sender`, `FileInfoSender` | 26 |
| 02 | Nguyễn Đình Hòa | Lập trình bên nhận | `Receiver`, `FileAssembler` (RandomAccessFile, tiến độ, SHA-256) | 26 |
| 03 | Nguyễn Ngọc Đông Nghi | Nâng cao và đối sánh | `NackSender`, `NackReceiver`, `TcpFileSender`, `TcpFileReceiver` | 26 |
| 04 | Hồ Thúy Phượng | Kiểm thử, số liệu, video | Bảng kiểm thử, Clumsy, Wireshark, `logs/`, báo cáo mục 2.1–2.2 | 22 |

Ghi chú: Nguyễn Văn Trưởng giữ kho Git và gộp bài (merge). Mọi thành viên tự commit module của mình.

## 2. Việc theo giai đoạn (7 ngày)

| Ngày | Việc | Người làm | Sản phẩm |
|---|---|---|---|
| 1 | Chốt giao thức, tạo kho Git, khung mã nguồn | Trưởng | `PROTOCOL.md`, `src/`, `.gitignore` |
| 1 | Điền thông tin nhóm, MSSV, IP ZeroTier 4 máy, hostname | Cả nhóm | Báo cáo mục 1.1 |
| 2 | `Protocol`, `PacketCodec`, `NetUtil` | Trưởng | Code + commit |
| 2–3 | `Sender` + `FileInfoSender` (chia khối, phát vòng, tốc độ gói/giây) | Trưởng | Code + commit |
| 2–3 | `Receiver` + `FileAssembler` | Hòa | Code + commit |
| 3–4 | NACK unicast + phát bù | Nghi | Code + commit |
| 4 | `TcpFileSender`/`TcpFileReceiver` để so sánh 1, 2, 3 máy | Nghi | Code + số liệu |
| 4 | Viết 8+ kịch bản kiểm thử trước khi chạy | Phượng | Bảng mục 2.1 |
| 5 | Chạy kiểm thử trên 4 máy: 3 máy nhận, vào muộn 50%, Clumsy 15% trên 1 máy, tăng tốc độ | Cả nhóm, Phượng chủ trì | Ảnh, Wireshark, `logs/*.csv` |
| 5 | Đo 3 lần mỗi trường hợp (0% và 15%, có/không NACK), tính trung bình | Phượng | Bảng mục 2.2 |
| 6 | Viết báo cáo mục 1.1–1.4 | Trưởng, Hòa, Nghi | `BAI08-NHOM02.docx` |
| 6 | Trả lời 2 câu hỏi phân tích, tự chấm điểm | Nghi + cả nhóm | Báo cáo mục 2.3, tự đánh giá |
| 6 | Quay và dựng video | Phượng dựng, cả nhóm quay | Link video |
| 7 | Rà soát, xuất PDF, đóng gói `BAI08-NHOM02-SRC.zip`, nộp | Trưởng | Hồ sơ nộp |

## 3. Phân công báo cáo

| Mục | Nội dung | Người viết |
|---|---|---|
| Đầu trang | Mã nhóm, lớp, thành viên, MSSV, vai trò, tỉ lệ, tham số, link Git, link video | Trưởng |
| 1.1 | Sơ đồ 4 máy, bảng hostname/IP/card mạng/vai trò, ảnh ipconfig/ifconfig | Trưởng + Hòa |
| 1.2 | Bảng định dạng gói multicast và unicast | Trưởng |
| 1.3 | Bảng chức năng cơ bản/nâng cao, ảnh minh chứng Hình 1, 2, … | Hòa + Nghi |
| 1.4 | Bảng lớp/phương thức quan trọng và thành viên viết | Mỗi người viết phần mình |
| 2.1 | Bảng kiểm thử 8+ kịch bản | Phượng |
| 2.2 | Điều kiện đo, bảng số liệu, tên tệp log | Phượng |
| 2.3 | Trả lời 2 câu hỏi phân tích | Nghi |
| Tự đánh giá | Bảng tự chấm | Cả nhóm |

## 4. Phân công video (khoảng 7 phút)

| Phần | Thời lượng | Người trình bày |
|---|---|---|
| Giới thiệu nhóm, đề, thành viên và vai trò | 0,5 phút | Trưởng |
| Sơ đồ máy, định dạng gói, các luồng | 1,5 phút | Trưởng |
| Demo gửi/nhận trên 3 máy | 1,5 phút | Trưởng (Sender) + Hòa (Receiver) |
| Demo nâng cao: NACK, máy vào muộn, so sánh TCP | 1,5 phút | Nghi |
| Kiểm thử mất gói, Wireshark, bảng số liệu | 1,5 phút | Phượng |
| Kết luận: làm được, chưa làm được, bài học | 0,5 phút | Phượng |

## 5. Quy ước làm việc

1. Mỗi tính năng 1 nhánh Git tên `ten-nguoi/tinh-nang`, commit ngắn gọn, có `DEVLOG.md`.
2. Không đưa file `.class` và tệp dữ liệu lớn vào Git.
3. Tên ảnh minh chứng: `TCxx-mayX.png`, phải thấy hostname/IP và đồng hồ hệ thống.
4. Log CSV để trong `logs/`, tên theo kịch bản, ví dụ `TC07-mayC-15pct.csv`.
5. Không sửa số đo cho đẹp. Kịch bản không đạt vẫn ghi nguyên nhân và cách sửa.

## 6. Thông tin cần điền

- [ ] MSSV 4 thành viên.
- [ ] Hostname, IP ZeroTier, card mạng, mạng vật lý của 4 máy.
- [ ] Link kho Git.
- [ ] Link video Google Drive.
- [ ] Tỉ lệ đóng góp chính thức (tạm tính 26/26/26/22).
