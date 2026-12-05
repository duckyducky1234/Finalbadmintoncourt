> Cập nhật 05/12/2026: Student ID đã bị loại khỏi ứng dụng. Các mô tả bên dưới là lịch sử phiên bản cũ. Cột legacy chỉ được giữ để bảo toàn dữ liệu.

# Admin và dữ liệu mẫu trên Neon

**Cập nhật ID:** đã đổi 80 ID người dùng/booking/vé sang UUID và cập nhật đồng bộ các khóa ngoại. Token QR, mật khẩu, số dư và giờ đặt giữ nguyên. Dấu nhận diện bộ dữ liệu nằm trong lý do giao dịch và reference `ducky-demo-v1-credit-*` của bút toán cấp số dư, không còn ở ID. Điều kiện chống seed lặp dùng reference này.

**Cập nhật cách hiển thị:** theo yêu cầu người dùng, sáu tài khoản trên Neon hiện dùng tên đầy đủ không có nhãn `[MẪU]`, email theo tên tại `student.example.invalid`, mã sinh viên `SV20260001`–`SV20260006` và mã đặt `DC-...`. Các mô tả tiền tố hiển thị bên dưới ghi lại phiên bản seed ban đầu. ID nội bộ `ducky-demo-v1-` và lý do bút toán vẫn được giữ để nhận diện dữ liệu giả lập; mật khẩu, số dư, lịch và vé không thay đổi. Email đăng nhập mới nằm trong `.runtime/NEON_ACCOUNTS.txt`. Đây vẫn không phải thông tin khách hàng hay giao dịch thực.

Đã tạo ngày 02/12/2026 trong `neondb`, schema `ducky_booking`. Đây là dữ liệu minh họa theo yêu cầu, không phải các khoản tiền hoặc khách hàng thật.

| Dữ liệu | Số lượng |
|---|---:|
| Admin | 1 |
| User mẫu đã xác minh | 6 |
| Sân | 4 |
| Booking đã thanh toán | 36 |
| Booking hủy do hết hạn (mẫu) | 2 |
| Vé QR | 36 |

Lịch mẫu từ 01/12/2026 đến 09/12/2026, có ca 1–2 giờ và nhiều khung giờ khác nhau. Từng booking đã thanh toán có giờ được giữ trong `booking_slots`, một vé và một bút toán trừ ví. Booking hủy không chiếm giờ, không trừ tiền và không có vé.

Mỗi User mẫu được cấp 1.500.000đ ban đầu bằng bút toán `ADJUSTMENT`, có lý do ghi rõ là số dư minh họa. Số dư hiện tại đã trừ các lượt đặt tương ứng; tổng sổ giao dịch khớp số dư ví. Không tạo yêu cầu chuyển khoản hay rút tiền giả.

## Đăng nhập và xem dữ liệu

- Mở `http://localhost:8088/badminton-booking/auth/login`.
- Thông tin đăng nhập Admin và User mẫu ở `.runtime/NEON_ACCOUNTS.txt` trên máy này. File được loại khỏi Git và ZIP.
- User mẫu có email `demo01@student.example.invalid` đến `demo06@student.example.invalid`; đây là địa chỉ hư cấu, không dùng gửi email.
- Admin xem lịch chi tiết ở `/admin/schedule`, danh sách tài khoản ở `/admin/users`, đọc mã vé ở `/admin/check-in`.
- Neon Console: Tables → neondb → ducky_booking → users/bookings/wallets/tickets.

Nhận diện dữ liệu mẫu: tên User bắt đầu `[MẪU]`, mã đặt bắt đầu `DEMO-`, ID nội bộ bắt đầu `ducky-demo-v1-`. Tài khoản Admin không nằm trong nhóm User mẫu. Không đưa mật khẩu vào tài liệu hoặc mã nguồn.

## Cách tạo bộ mẫu trên một database khác khi cần

Script chỉ chạy khi gọi rõ `scripts/seed-demo.ps1`, không chạy khi website khởi động. Cần schema đã khởi tạo, 4 sân, cấu hình Admin và biến môi trường riêng `DEMO_ACCOUNT_PASSWORD` tối thiểu 12 ký tự. Không lưu mật khẩu thật vào script.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-demo.ps1 -ConfigFile .env
```

Thao tác tạo dữ liệu mẫu chạy trong transaction; xung đột giờ hoặc dữ liệu làm rollback bộ mẫu. Nếu nhóm User `ducky-demo-v1-` đã tồn tại thì bỏ qua, không cộng lại tiền, không thay mật khẩu, không nhân đôi booking. Các ngày đặt được tính theo múi giờ Việt Nam tại lần chạy đầu. Script không làm mới lịch mỗi lần mở website.

Kết nối Neon dùng pool: mọi transaction đọc/ghi chọn schema bằng `SET LOCAL search_path`; không phụ thuộc vào trạng thái phiên PostgreSQL trước đó. SMTP và ngân hàng vẫn cần cấu hình riêng trước khi sử dụng thực tế.
