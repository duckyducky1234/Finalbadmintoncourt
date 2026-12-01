# Ducky Court frontend

Frontend User theo UI01–UI43 của Ducky_Court_Frontend_Scenes.docx: trang chủ, đăng nhập/đăng ký/xác minh, lịch và giữ sân, thanh toán/vé QR, lịch sử, ví/nạp/rút, menu tài khoản và bố cục điện thoại. Các scene Admin không có trong tài liệu nên vẫn để khung trống.

## Xem riêng frontend

Từ thư mục dự án, cần Node.js và Python đã có trên máy:

```powershell
node src/main/webapp/build-preview.mjs
```

Script in ra thư mục HTML đã build, lệnh chạy HTTP server và URL xem thử. Chạy lệnh `python -m http.server ...` được in ra trong terminal khác, sau đó mở URL. Dùng Ctrl+C ở terminal server để dừng. Có thể chọn thư mục output bằng `--out`; output phải ở ngoài source.

Công cụ chỉ tạo HTML/assets tĩnh từ JSP include. Không chạy Servlet, Maven, database hoặc API giả trên server. Khi viết tiếp frontend, chạy lại script rồi tải lại trang.

## Chế độ dữ liệu

Mặc định adapter ở chế độ API thật và báo chưa kết nối khi backend chưa có. `?demo=1` hoặc nút Bật bản trải nghiệm cho phép dùng dữ liệu mẫu trên trình duyệt. `?scene=UI01` và bộ chọn scene trong hộp thoại Về bản trải nghiệm mở các trạng thái tham chiếu. Chọn scene sẽ thay dữ liệu mẫu của lần thử trước; khôi phục dữ liệu mẫu thông thường có hộp thoại xác nhận.

Trong demo, giờ giữ sân được lưu bằng expiresAt và không reset khi đổi trang hoặc tải lại. Nút báo chuyển khoản không cộng số dư. Yêu cầu rút chỉ khóa tiền mẫu; chưa có ngân hàng hoặc Admin xử lí. Pending nạp quá24giờ bị loại khỏi danh sách; scene UI32 là ảnh trạng thái riêng để đối chiếu tài liệu cũ. QR vé và QR nạp đều đánh dấu minh họa. Không nhập mật khẩu, dữ liệu ngân hàng hoặc thông tin cá nhân thật; password không được lưu trong bộ dữ liệu demo.

## Điểm ghép backend sau này

`assets/js/api.js` tập trung lời gọi API; `demo.js` chỉ giữ bộ dữ liệu prototype được bật rõ ràng. HTML/JSP không gọi JDBC. Header nhận contextPath/CSRF từ JSP khi tích hợp; live API phải trả JSON, session và thời gian server. Giá 60.000đ/giờ,4sân là dữ liệu mẫu, không phải cấu hình vận hành.

Java, SQL, pom.xml và WEB-INF/web.xml được giữ nguyên theo phạm vi chỉ làm frontend. Vì backend/config còn để trống, hiện dùng công cụ build preview này để xem độc lập; chưa chạy toàn bộ dự án bằng Maven/Tomcat.
