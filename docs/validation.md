> Cập nhật 05/12/2026: Student ID đã bị loại khỏi ứng dụng. Các mô tả bên dưới là lịch sử phiên bản cũ. Cột legacy chỉ được giữ để bảo toàn dữ liệu.

# Kết quả kiểm tra — 02/12/2026

## Hiện tại: đăng ký không OTP, mọi email hợp lệ — 04/12/2026

Yêu cầu này thay thế giới hạn email VGU trước đó. `EMAIL_VERIFICATION_REQUIRED=false`; đăng ký tạo tài khoản hoạt động, ví 0đ và tự đăng nhập, không gọi SMTP. StudentID và số điện thoại vẫn bắt buộc. OTP được giữ để bật sau. `verified=true` trong chế độ này chỉ biểu thị tài khoản đã kích hoạt, không xác nhận quyền sở hữu email.

`mvn verify`: **29 tests, 0 failures, 0 errors, 0 skipped**, dùng PostgreSQL kiểm thử riêng. Kiểm tra thêm đăng ký không gửi email, ví ban đầu, email trùng, và tài khoản chờ OTP cũ chỉ được kích hoạt sau khi nhập đúng mật khẩu.

Kiểm tra Edge/Playwright trên Tomcat nối Neon thật: gửi form đăng ký → tự đến trang chủ, USER đã kích hoạt, ví 0đ; đăng xuất và đăng nhập lại thành công; không lỗi JavaScript. Đã xóa đúng tài khoản kiểm thử tạm và ví của nó, không thay đổi bộ dữ liệu mẫu. SMTP chưa cấu hình nhưng không cần cho luồng đăng ký hiện tại.

Tài liệu ôn: [Vấn đáp 3 tầng](viva-study-guide-vi.md).

## Lịch sử yêu cầu: email VGU và font giao diện — 04/12/2026

Đăng ký lại giới hạn chính xác `@student.vgu.edu.vn`; không áp dụng hồi tố cho đăng nhập của tài khoản đã có hoặc Admin. Bộ test mới kiểm tra email VGU, chữ hoa tên miền, email cá nhân và tên miền giả mạo. Kết quả: **27 tests, 0 failures/errors/skipped**. Các ghi chú mở email cá nhân phía dưới là lịch sử yêu cầu cũ.

Đổi font chung sang Segoe UI (Roboto/Arial dự phòng), giảm độ đậm và độ sít của tiêu đề, sửa khoảng trắng tiêu đề mobile. Kiểm tra trình duyệt xác nhận font áp dụng, thông báo domain đúng, backend từ chối email cá nhân; ảnh desktop 1440px và mobile 390px không tràn ngang. SMTP vẫn chưa cấu hình nên chưa gửi OTP thật.

## Mở đăng ký cho mọi tên miền email — 03/12/2026

Theo yêu cầu mới, đã bỏ giới hạn email trường và cập nhật nhãn/hướng dẫn trên giao diện. Kiểm thử thêm Gmail, Outlook, email sinh viên, tên miền khác và các email sai định dạng. Kết quả `mvn verify`: **26 tests, 0 failures/errors/skipped**. OTP và kiểm tra trùng email giữ nguyên; SMTP chưa cấu hình thì chưa gửi được mã thật. StudentID vẫn là trường bắt buộc theo form hiện có.

## Rà soát bổ sung ngày 03/12/2026

Chạy lại `mvn verify` với PostgreSQL kiểm thử riêng sau sửa luồng tiếp tục xác minh email, kiểm tra retry rút tiền và kiểm tra giờ sau khóa sân: **24 tests, 0 failures, 0 errors, 0 skipped**. AuthServiceTest có 5 bài, WithdrawalServiceTest có 3 bài; các bộ còn lại giữ số lượng như lần trước. Kiểm tra cú pháp toàn bộ JavaScript đạt. Chi tiết thay đổi và cấu hình còn thiếu ở `completion-review.md`. Lần chạy đầu không kết nối được PostgreSQL kiểm thử đang dừng; sau khi khởi động lại database local, toàn bộ bộ test chạy thành công. Không chạy bộ test xóa/tạo schema trên Neon.

## Cập nhật sau khi nối Neon và tạo bộ mẫu

Đã nối Neon, tạo Admin và dữ liệu mẫu được mô tả trong `neon-demo-data.md`. Đã sửa lỗi schema qua transaction pool bằng `SET LOCAL search_path` cho cả giao dịch đọc và ghi. Chạy lại `mvn verify` với PostgreSQL local: **21 tests, 0 failures/errors/skipped**, gồm bài mới `TransactionSchemaIT` mô phỏng phiên kết nối mất schema.

Kiểm tra trình duyệt trên Neon thành công: đăng nhập Admin và User mẫu, xem lịch sử/ví, kiểm tra vé QR, xem lịch Admin và danh sách tài khoản; không có lỗi JavaScript. Truy vấn trực tiếp xác nhận 10 bảng, 1 Admin, 6 User mẫu, 36 booking PAID, 2 CANCELLED và 36 vé; số dư mẫu khớp sổ giao dịch. Những ghi chú chưa kết nối Neon phía dưới là kết quả của giai đoạn kiểm thử local trước đó; SMTP, ngân hàng và camera vật lý vẫn chưa kiểm tra thật.

## Phạm vi và bản frontend

Đối chiếu frontend trong ZIP mới do người dùng gửi với ZIP gốc: 171 file ở mỗi bản, không có khác biệt nội dung. Giữ giao diện User có sẵn, nối API thật và bổ sung màn hình Admin theo tài liệu yêu cầu. Backend dùng Java 21, Jakarta Servlet/JSP, JDBC và PostgreSQL; không dùng Spring Boot.

Yêu cầu đối chiếu: `Badminton_Booking_Project_Structure.md` và `Ducky_Court_Frontend_Scenes.docx`. Bản này có User/Admin; không thêm Host ngoài phạm vi hai tài liệu.

## Build và kiểm thử tự động

Chạy `mvn verify` bằng JDK 21 với PostgreSQL 17 kiểm thử riêng tại localhost. Kết quả: **20 tests, 0 failures, 0 errors, 0 skipped**. WAR tạo tại `target/badminton-booking.war`.

| Bộ kiểm thử | Số bài |
|---|---:|
| AuthServiceTest | 3 |
| BookingServiceTest | 3 |
| TicketServiceTest | 1 |
| TopUpServiceTest | 3 |
| WithdrawalServiceTest | 2 |
| AccessControlIT | 1 |
| BookingConcurrencyIT | 1 |
| TopUpApprovalIT | 3 |
| WalletTransactionIT | 3 |

Bao gồm xác minh OTP và giới hạn thử sai; quyền sở hữu; tranh chấp giữ cùng giờ; thanh toán lặp; không đủ tiền; hết hạn giữ; duyệt nạp đồng thời chỉ cộng một lần; khóa/giải khóa tiền rút; kiểm tra vé nhiều lần. Mỗi bài database tạo schema kiểm thử riêng và dọn schema đó.

Nếu không đặt `TEST_DATABASE_URL`, các bài phụ thuộc PostgreSQL sẽ skipped. Kết quả trên được thực hiện có database thật, không dựa vào trạng thái skipped.

## Kiểm tra trình duyệt

Chạy Tomcat 10.1 và Microsoft Edge qua Playwright với backend thật, không bật dữ liệu demo trình duyệt:

- Đăng nhập User, tải cấu hình và lịch 4 sân.
- Giữ sân, thanh toán từ ví, xác nhận trạng thái PAID và vé QR.
- Mở lịch sử đặt sân, popup vé và ví.
- Đặt sân qua giao diện: chọn ngày/giờ, giữ sân, thanh toán, mở vé.
- Tạo yêu cầu nạp, báo đã chuyển khoản và tạo yêu cầu rút bằng dữ liệu kiểm thử.
- Đăng nhập Admin, đọc ảnh QR được server tạo, kiểm tra lại cùng vé bằng mã.
- Duyệt yêu cầu nạp hai lần, từ chối yêu cầu rút để giải khóa.
- Mở đủ 5 trang Admin: kiểm tra vé, lịch sân, nạp, rút, tài khoản.
- Kiểm tra hiển thị desktop và lịch sân ở chiều rộng 390px; lịch có cuộn để xem đủ sân/giờ.
- Không ghi nhận lỗi JavaScript trong lượt chạy hoàn tất.

Đã sửa lỗi thư viện jsQR rỗng từ frontend gốc, mã hóa tiếng Việt ở JSP fragments, và việc gửi form đăng nhập trước khi API khởi tạo xong. Thư viện jsQR 1.4.0 kèm giấy phép nằm trong assets/vendor.

## Giới hạn đã biết và cấu hình còn chờ

- Neon đã kết nối; kiểm thử tự động có thao tác tạo/xóa schema chỉ chạy trên PostgreSQL local riêng.
- Chưa gửi email qua SMTP thật. Đăng ký hiện tại không cần SMTP; chỉ cấu hình và kiểm tra hộp thư khi bật OTP trở lại.
- Chưa xác minh bằng camera vật lý. Đọc ảnh QR và nhập mã vé đã chạy thành công.
- Tài khoản nhận tiền MB đã cấu hình từ ảnh người dùng. Bộ dữ liệu mẫu vẫn là dữ liệu giả; chưa chuyển tiền thật để kiểm tra. Admin đối chiếu và xác nhận thủ công, không có webhook ngân hàng.
- Chưa thực hiện kiểm thử tải lớn hoặc triển khai HTTPS trên máy chủ công khai.

Kiểm tra Neon hiện tại được ghi ở đầu tài liệu; chưa xác nhận SMTP, camera vật lý hay chuyển khoản ngân hàng thật. Hướng dẫn cấu hình và chạy nằm trong README.

## Cấu hình MB nhận tiền — 04/12/2026

Đọc QR ảnh gốc để đối chiếu BIN và số tài khoản; cấu hình riêng trong .env, bổ sung BANK_LABEL hiển thị tên ngân hàng. Build WAR thành công. Kiểm tra qua trình duyệt/API trên Neon: tạo yêu cầu nạp tạm 10.000đ, xác nhận ngân hàng/chủ tài khoản, phân tích payload QR đúng số tài khoản, số tiền, mã đối chiếu và CRC. Ví không thay đổi. Không bấm báo chuyển, không duyệt và không chuyển tiền thật. Đã xóa đúng yêu cầu kiểm thử tạm. Chưa xác nhận quét bằng app ngân hàng hoặc tiền vào thực tế.

## Chú giải lịch sân — 04/12/2026

Bốn màu: trắng = trống, cam = lịch của người đang đăng nhập, xanh đậm = đã đặt/đang giữ bởi người khác, xám = giờ không còn nhận đặt (đã qua hoặc còn dưới 5 phút). Giữ nhãn riêng cho booking PENDING. Backend chỉ thêm isOwn theo session, không xuất accountId hoặc thông tin cá nhân trong lịch công khai. Build thành công; kiểm tra trình duyệt desktop/mobile, màu sở hữu, khách chưa đăng nhập, không rò rỉ thông tin và không tràn ngang. Chưa thêm chức năng Admin đóng sân thủ công.

## Sửa cache giao diện lịch sân — 04/12/2026

Thêm assetVersion theo lần khởi động ứng dụng vào URL CSS/JavaScript và Cache-Control: no-cache cho assets. Tránh HTML mới nhưng CSS/JS cũ từ trình duyệt. Build thành công; kiểm tra lịch trên tab trình duyệt thực thấy chú giải cam/xanh/xám và ô sân đúng màu.

## Mở lại vé từ lịch của bạn — 04/12/2026

Ô thuộc tài khoản hiện tại có thể bấm: PAID mở DuckyTicket, PENDING mở DuckyBooking để tiếp tục thanh toán. Chỉ trả bookingId cho ô của chính người đang đăng nhập (hoặc lịch Admin có quyền); khách/người khác không nhận ID trên lịch công khai. TicketService vẫn kiểm tra chủ booking. Kiểm tra trình duyệt mở/đóng/mở lại QR giữ nguyên mã vé, màu và giao diện mobile không đổi. Không thực hiện thanh toán hay thay đổi số dư.
