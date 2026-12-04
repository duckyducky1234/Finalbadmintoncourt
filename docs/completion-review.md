# Trạng thái bản nộp — 04/12/2026

Nguồn hiện tại và cách chạy được mô tả trong README. Kết quả rà soát cuối ở submission-checklist.md; nhật ký các đợt trước ở validation.md.

Đã hoàn thiện các luồng User/Admin, đăng ký không OTP, lịch sân, giữ chỗ/thanh toán, ví, nạp/rút có kiểm tra thủ công và vé QR. Backend dùng transaction, kiểm tra quyền, CSRF, mã hóa băm mật khẩu và truy vấn SQL có tham số. Neon và MB đã cấu hình riêng trên máy tác giả; không đóng gói thông tin xác thực.

OTP còn giữ nhưng tắt; không phải chức năng lỗi/chưa có code. Mọi email hợp lệ đều đăng ký được. Không có Host hay ví doanh thu Admin. Màu đóng trên lịch là khung giờ không còn nhận đặt; không có Admin đóng sân thủ công. Không tự nhận webhook hoặc chuyển tiền ngân hàng.

Đây là bản chạy demo/nộp mã nguồn, không phải chứng nhận đã sẵn sàng vận hành thương mại. Chưa kiểm tra camera vật lý, tiền thật, tải lớn và triển khai HTTPS công khai.
