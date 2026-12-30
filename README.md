# Bài 08 – UDP Multicast (Nhóm 02)

Đề giao: **BT03 – Phân phối tệp tin đồng thời qua multicast**
Môn: Lập trình mạng máy tính – Lớp 23DTHE4 – Nhóm 02.

## Tham số nhóm

- Định danh gói: `M021`
- Địa chỉ multicast: `239.255.2.1`, cổng 5020, TTL 1
- Cổng unicast (NACK): 5021
- Khối dữ liệu: 1024 byte, tệp thử tối thiểu 20 MB
- Tỉ lệ mất gói khi kiểm thử: 15% (Clumsy, `udp.DstPort == 5020`)

## Thành viên

| STT | Họ và tên | MSSV | Vai trò | Tỉ lệ (%) |
|---|---|---|---|---|
| 01 | Nguyễn Văn Trưởng | (điền) | Nhóm trưởng, thiết kế giao thức, Sender | 26 |
| 02 | Nguyễn Đình Hòa | (điền) | Receiver | 26 |
| 03 | Nguyễn Ngọc Đông Nghi | (điền) | NACK, so sánh TCP | 26 |
| 04 | Hồ Thúy Phượng | (điền) | Kiểm thử, số liệu, video | 22 |

Xem phân công chi tiết trong `PHANCONG.md`.

## Cấu trúc thư mục

```
.
├── README.md            file này
├── PROTOCOL.md          thiết kế định dạng gói tin
├── PHANCONG.md          phân công và kế hoạch 7 ngày
├── DEVLOG.md            nhật ký phát triển
├── BAI08-NHOM02.docx    báo cáo (xuất PDF khi nộp)
├── src/bt03/            mã nguồn Java
│   ├── common/          Protocol, PacketCodec, NetUtil
│   ├── sender/          Sender, FileInfoSender, NackReceiver
│   ├── receiver/        Receiver, FileAssembler, NackSender
│   └── tcp/             TcpFileSender, TcpFileReceiver (so sánh)
├── logs/                log CSV và log kiểm thử
├── docs/images/         ảnh minh chứng, đặt tên TCxx-mayX.png
└── data/                tệp thử (không đưa vào Git)
```

## Yêu cầu môi trường

- Java SE 11 trở lên (máy hiện có Java 22).
- ZeroTier One cho 4 máy (mạng ảo chung).
- Clumsy và Wireshark trên máy kiểm thử.
- Mở tường lửa UDP cổng 5020 và 5021 trên từng máy.

## Cách biên dịch và chạy

Biên dịch:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

Tạo tệp thử 25 MB:

```bash
mkdir -p data
head -c 26214400 /dev/urandom > data/mau25mb.bin
```

Xem tên card mạng:

```bash
java -cp out bt03.common.NetUtil
```

Chạy Sender (thay `<card>` bằng tên card mạng, `<số vòng>` = 0 để phát đến khi nhấn Enter):

```bash
java -cp out bt03.sender.Sender data/mau25mb.bin "<card>" <gói/giây> <số vòng>
```

Kiểm tra nhanh Sender mà không cần máy nhận (gửi 3 vòng):

```bash
java -cp out bt03.sender.Sender data/mau25mb.bin "<card>" 2000 3
```

Chạy Receiver:

```bash
java -cp out bt03.receiver.Receiver <card> <thư mục lưu>
```

> Các lệnh trên là dự kiến, cập nhật lại sau khi code xong.

## Kiểm thử nhanh

- Clumsy: lọc `udp.DstPort == 5020`, chọn Drop, Chance 15%, bấm Start trước khi chạy Receiver.
- Wireshark: lọc `ip.dst == 239.255.2.1 && udp.port == 5020`.
- Kiểm tra máy đã vào nhóm: `netsh interface ipv4 show joins`.
