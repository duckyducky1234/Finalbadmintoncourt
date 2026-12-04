# Rà soát bản nộp — 04/12/2026

## Kết quả

- Java 21/Maven `clean verify`: 31 tests, 0 failures, 0 errors, 0 skipped. Kiểm thử DB dùng PostgreSQL local riêng, không tạo/xóa schema trên Neon.
- Bao gồm đăng ký không OTP/OTP tùy chọn, đặt sân đồng thời, hết hạn giữ chỗ, thanh toán/rollback, chống xử lý lặp, nạp/rút, quyền xem vé và quyền sở hữu lịch.
- Tất cả JavaScript qua node --check; 6 script PowerShell qua parser.
- Không có file nguồn rỗng, thiếu JSP include hoặc asset được tham chiếu trực tiếp.
- Kiểm tra HTTP bản chạy thật: 4 trang User, 5 trang Admin, 22 asset; khách không đọc ví; User không truy cập API Admin; POST thiếu CSRF bị chặn.
- Trước đóng gói đã kiểm tra giao diện desktop/mobile, màu lịch, mở QR hai lần cùng mã; đăng ký không OTP và QR nạp MB đã kiểm tra ở các lần sửa trước. Xem validation.md.

## Đã dọn

Chuyển ra ngoài bản nộp: build-preview.mjs, FRONTEND.md của bản frontend độc lập, font Be Vietnam Pro không được dùng, nhật ký/hook nâng cấp Java cũ và merge-audit lịch sử. Bản sao cục bộ trong .runtime/submission-cleanup-backup, không đóng gói.

Giữ demo.js vì còn được gọi ở chế độ demo tùy chọn, giữ OTP vì có cấu hình bật lại, giữ thư viện QR và license vì đang sử dụng. Không xóa các lớp/interface chỉ vì ít lời gọi khi chúng phục vụ cấu trúc OOP hiện tại.

## Thành phần ZIP

Chỉ source, test, database scripts, tài liệu hiện tại, scripts chạy, pom.xml, .gitignore và .env.example. Không có .env thật, mật khẩu Admin/Neon, .runtime, .tools, target, log hoặc database dump. Có manifest SHA-256 từng file để đối chiếu.

## Điều kiện chạy và giới hạn

Trên máy khác cần JDK 21, tải Maven/Tomcat, tạo .env riêng và khởi tạo PostgreSQL/Neon theo README. Không phải ZIP offline tự chạy. DB/schema và bộ dữ liệu sống trên Neon không được nhúng.

OTP tắt theo yêu cầu; chưa có ví doanh thu Admin/Host/đóng sân thủ công. Ngân hàng xác nhận thủ công; chưa thử giao dịch tiền thật, camera vật lý, tải lớn hoặc HTTPS công khai. Bản nộp phục vụ demo các chức năng đã mô tả, không phải cam kết mọi tiêu chí báo cáo của giáo viên hay chứng nhận production.
