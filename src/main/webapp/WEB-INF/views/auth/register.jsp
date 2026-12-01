<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="../fragments/header.jspf" %>
<main class="page container auth-page" id="main-content" data-page="register">
  <section class="auth-layout auth-layout-register" aria-labelledby="register-title">
    <div class="auth-visual">
      <p class="auth-kicker"><span aria-hidden="true"></span>MỘT SÂN CẦU · NHIỀU KẾT NỐI</p>
      <h1 class="auth-visual-title">Đừng để cuộc hẹn<br>chỉ nằm trong<br><span>nhóm chat.</span></h1>
      <p class="auth-visual-copy">Chọn sân. Rủ bạn. Ra chơi.<br>Ducky Court lo phần đặt lịch.</p>
      <img class="auth-court-art" src="${pageContext.request.contextPath}/assets/images/court.svg" alt="" aria-hidden="true">
    </div>
    <div class="auth-content auth-content-register">
      <div class="auth-heading">
        <h2 id="register-title">Bắt đầu trận cầu đầu tiên.</h2>
        <p>Tạo tài khoản bằng email sinh viên của bạn.</p>
      </div>
      <form id="register-form" class="auth-form" novalidate>
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="field">
          <label class="field-label" for="register-name">Họ và tên</label>
          <input class="field-input" id="register-name" name="fullName" autocomplete="name" placeholder="Nguyễn Văn An" maxlength="160" required data-label="họ và tên">
        </div>
        <div class="field">
          <label class="field-label" for="register-email">Email sinh viên</label>
          <input class="field-input" id="register-email" name="email" type="email" autocomplete="email" placeholder="you@university.edu.vn" maxlength="254" required data-label="email sinh viên" aria-describedby="register-email-hint">
          <small class="auth-field-hint muted" id="register-email-hint" data-email-domain-hint>Vui lòng dùng email sinh viên do trường cấp.</small>
        </div>
        <div class="auth-field-row">
          <div class="field">
            <label class="field-label" for="register-phone">Số điện thoại</label>
            <input class="field-input" id="register-phone" name="phone" type="tel" autocomplete="tel" placeholder="09xx xxx xxx" maxlength="24" required data-label="số điện thoại">
          </div>
          <div class="field">
            <label class="field-label" for="register-student-id">StudentID</label>
            <input class="field-input" id="register-student-id" name="studentId" autocomplete="off" placeholder="Mã số sinh viên" maxlength="64" required data-label="mã số sinh viên">
          </div>
        </div>
        <div class="auth-field-row">
          <div class="field">
            <label class="field-label" for="register-password">Mật khẩu</label>
            <div class="auth-password-field">
              <input class="field-input" id="register-password" name="password" type="password" autocomplete="new-password" placeholder="Tối thiểu 8 ký tự" minlength="8" maxlength="128" required data-label="mật khẩu" aria-describedby="register-password-hint">
              <button class="auth-password-toggle" type="button" data-password-toggle="register-password" aria-label="Hiện mật khẩu" aria-pressed="false">Hiện</button>
            </div>
          </div>
          <div class="field">
            <label class="field-label" for="register-confirm-password">Nhập lại mật khẩu</label>
            <div class="auth-password-field">
              <input class="field-input" id="register-confirm-password" name="confirmPassword" type="password" autocomplete="new-password" placeholder="Nhập lại mật khẩu" minlength="8" maxlength="128" required data-label="mật khẩu nhập lại" aria-describedby="register-password-hint">
              <button class="auth-password-toggle" type="button" data-password-toggle="register-confirm-password" aria-label="Hiện mật khẩu nhập lại" aria-pressed="false">Hiện</button>
            </div>
          </div>
        </div>
        <p class="auth-field-hint muted" id="register-password-hint">Tối thiểu 8 ký tự để kiểm tra giao diện. Chính sách thực tế do máy chủ quyết định.</p>
        <p class="error-note auth-form-error" data-form-error role="alert" aria-live="polite" hidden></p>
        <button class="btn btn-primary btn-block" type="submit"><span data-button-label>Tạo tài khoản</span><span aria-hidden="true">→</span></button>
      </form>
      <p class="auth-switch">Đã có tài khoản? <a href="${pageContext.request.contextPath}/auth/login" data-route="login">Đăng nhập</a></p>
      <p class="info-note auth-mode-note" data-auth-mode-note>Máy chủ sẽ kiểm tra email sinh viên và tính duy nhất của thông tin. Frontend chỉ kiểm tra định dạng cơ bản.</p>
    </div>
  </section>
</main>
<%@ include file="../fragments/footer.jspf" %>
