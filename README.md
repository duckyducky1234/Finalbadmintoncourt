# Ducky Court — bài nộp mã nguồn

Java 21 · Jakarta Servlet/JSP · JDBC · PostgreSQL/Neon · Tomcat 10.1. Không dùng Spring Boot hay ORM.

## Chức năng hiện tại

- User/Admin, đăng ký email/mật khẩu không OTP; mọi email hợp lệ được chấp nhận. Số điện thoại vẫn bắt buộc; không thu thập Student ID. Đăng ký không xác minh quyền sở hữu email.
- Lịch sân 06:00–21:00, chọn ngày hôm nay đến 7 ngày tiếp theo, đặt các giờ liên tiếp, giữ chỗ 5 phút.
- Màu lịch: trắng trống; cam lịch của bạn; xanh đậm đã đặt/đang giữ của người khác; xám giờ không còn nhận đặt. Bấm ô của bạn để mở vé hoặc tiếp tục thanh toán.
- Ví User, nạp/rút có Admin đối chiếu thủ công; thanh toán sân và vé QR; lịch sử giao dịch.
- Admin xem lịch và người đặt, kiểm tra vé, duyệt nạp, xử lý rút, điều chỉnh ví có lý do.
- Không có Host, không có ví doanh thu Admin, không tự chuyển tiền ngân hàng. QR vé khác QR chuyển khoản.

## 1. Chạy bản có sẵn trên máy tác giả bằng VS Code

File → Open Folder → `D:\Finalbadmintoncourt-main\Finalbadmintoncourt-main` (thư mục có pom.xml).
Terminal → New Terminal → PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/stop.ps1
powershell -ExecutionPolicy Bypass -File scripts/start.ps1 -ConfigFile .env -Port 8088
```

Mở http://localhost:8088/badminton-booking/home. Không dùng Go Live. Sửa code thì lưu và chạy lại hai lệnh trên. Chỉ dùng `-SkipBuild` khi muốn chạy WAR cũ không đổi. Log ở `.runtime/tomcat/logs`.

## 2. Chạy từ ZIP trên máy khác

ZIP không chứa mật khẩu, .env, tài khoản riêng, công cụ Maven/Tomcat, cache hoặc database dump. Cần internet tải dependencies và một PostgreSQL/Neon đã cấu hình. ZIP không phải ứng dụng tự chạy offline.

1. Giải nén, mở thư mục có `pom.xml` trong VS Code. Cài JDK 21, đặt `JAVA_HOME` nếu không nằm trong `C:/Program Files/Java/jdk-21*`.
2. Mở PowerShell tại thư mục gốc:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/install-tools.ps1
```

3. Chỉ khi chưa có `.env`, tạo từ mẫu:

```powershell
Copy-Item .env.example .env
```

4. Điền `.env`: `DATABASE_URL` dạng `jdbc:postgresql://HOST:5432/DB?sslmode=require`, `DATABASE_USER`, `DATABASE_PASSWORD`, `DATABASE_SCHEMA=ducky_booking`. Với PostgreSQL local, cấu hình URL/SSL theo server local. Điền `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME` để tạo Admin ban đầu; dùng mật khẩu riêng ít nhất 8 ký tự. Không gửi file này lên GitHub.
5. Khởi tạo database riêng đã chọn (không chạy để tự sửa schema cũ không tương thích):

```powershell
powershell -ExecutionPolicy Bypass -File scripts/database.ps1 -Initialize
```

6. Chạy:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/start.ps1 -ConfigFile .env -Port 8088
```

Script đọc .env, build WAR và chạy Tomcat. Đăng ký User qua web; Admin đăng nhập bằng thông tin ở bước 4. Với database trống, đây là bước tạo tài khoản, không có mật khẩu mặc định.

## 3. Cấu hình nạp/rút và dữ liệu demo

`BANK_BIN`: mã ngân hàng; `BANK_ACCOUNT`: số tài khoản; `BANK_NAME`: tên chủ tài khoản; `BANK_LABEL`: tên ngân hàng hiển thị. Máy tác giả đã cấu hình MB trong .env riêng, ZIP không mang cấu hình tài khoản đó. Chưa điền ngân hàng thì tạo yêu cầu nạp bị từ chối với thông báo cấu hình.

Chuyển khoản thật vào ngân hàng, không vào ví Admin. User bấm báo chuyển khoản không tự cộng tiền. Admin đối chiếu sao kê rồi duyệt thì cộng ví User. User thanh toán sân thì trừ ví User và ghi sổ giao dịch; chưa cộng doanh thu vào ví Admin. Rút tiền giữ số dư khả dụng; Admin chuyển khoản ngoài web trước khi xác nhận hoàn tất hoặc từ chối để giải khóa.

Để demo không chuyển tiền thật, Admin có thể dùng chức năng điều chỉnh ví, ghi rõ lý do “Nạp số dư mô phỏng để demo”. Không dùng thao tác này để khẳng định có tiền thật. Có thể tạo bộ dữ liệu mẫu trên database demo riêng bằng `scripts/seed-demo.ps1` sau khi đặt `DEMO_ACCOUNT_PASSWORD` riêng trong môi trường. Không dùng dữ liệu mẫu làm doanh thu thực.

`EMAIL_VERIFICATION_REQUIRED=false` là chế độ hiện tại, không cần SMTP. Muốn bật OTP cho đăng ký mới, đặt true và điền SMTP. Mã nguồn OTP được giữ có chủ đích.

## 4. Kiểm thử

Bộ kiểm thử database chỉ chạy khi có `TEST_DATABASE_URL`, dùng database thử riêng. Tuyệt đối không trỏ vào Neon chứa dữ liệu vận hành. Mỗi bài tạo và xóa schema thử của nó.

```powershell
$env:TEST_DATABASE_URL='jdbc:postgresql://127.0.0.1:5432/ducky_test'
$env:TEST_DATABASE_USER='ducky_test'
$env:TEST_DATABASE_PASSWORD='MAT_KHAU_DATABASE_THU'
& .tools/apache-maven-3.9.11/bin/mvn.cmd clean verify
```

Cần JAVA_HOME/PATH trỏ JDK 21. Không có TEST_DATABASE_URL thì bài phụ thuộc database bị skipped; build thành công lúc đó không có nghĩa đã kiểm tra đầy đủ database. Kết quả rà soát bản nộp xem `docs/submission-checklist.md`.

## 5. Cấu trúc và tài liệu

- `src/main/java`: Servlet, Service, DAO, model/DTO, filter, cấu hình và tích hợp.
- `src/main/webapp`: JSP/CSS/JS, ảnh và thư viện QR kèm giấy phép.
- `database`: schema, indexes, seed sân, truy vấn kiểm tra.
- `src/test`: unit/integration tests và fixtures.
- `scripts`: cài công cụ, tạo DB, chạy/dừng và seed mẫu có chủ đích.
- `docs/viva-study-guide-vi.md`: 3-tier, OOP, luồng xử lý và 30 câu hỏi vấn đáp.
- `docs/project-explained-vi.md`: nhiệm vụ từng nhóm/file.
- `docs/architecture.md`, `api-contract.md`, `database.md`, `screen-map.md`: thiết kế/API/database/giao diện.
- `docs/validation.md`: lịch sử kiểm thử; mục cũ có thể mô tả yêu cầu đã được thay thế.

Giới hạn: chưa triển khai HTTPS công khai, chưa xác nhận camera vật lý/chuyển khoản thật, chưa có đóng sân thủ công. Bộ dữ liệu đã có trên Neon không được nhúng vào ZIP. Không cam kết đáp ứng các phần báo cáo/tiêu chí chấm điểm ngoài mã nguồn chưa được đối chiếu trong lần rà soát này.

## Migration bỏ Student ID

Xem database/migrations/README.md và 005_remove_student_requirement.sql. Không chạy tự động trên Neon; giữ cột cũ nullable để bảo toàn dữ liệu. Đăng ký mới không đọc/ghi cột này. Brevo HTTPS và SMTP dự phòng vẫn giữ nguyên theo EMAIL_PROVIDER.
