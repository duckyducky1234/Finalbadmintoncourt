package com.ducky.booking.filter;

import com.ducky.booking.config.AppContext;
import com.ducky.booking.controller.BaseServlet;
import com.ducky.booking.exception.BusinessException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

public final class AuthenticationFilter implements Filter {
  private static final Set<String> PUBLIC =
      Set.of(
          "/",
          "/index.jsp",
          "/home",
          "/schedule",
          "/auth/login",
          "/auth/register",
          "/auth/verify-email",
          "/api/account",
          "/api/config",
          "/api/schedule",
          "/api/auth/login",
          "/api/auth/register",
          "/api/auth/verification",
          "/api/auth/verify-email",
          "/api/auth/resend");

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    String path = req.getServletPath();
    if (path.startsWith("/assets/") || PUBLIC.contains(path)) {
      chain.doFilter(req, res);
      return;
    }
    HttpSession session = req.getSession(false);
    Object id = session == null ? null : session.getAttribute(BaseServlet.USER_ID);
    if (id == null) {
      if (path.startsWith("/api/"))
        throw new BusinessException("AUTH_REQUIRED", "Bạn cần đăng nhập để tiếp tục.", 401);
      String next =
          path.equals("/wallet") ? "wallet" : path.equals("/bookings/history") ? "history" : "home";
      res.setStatus(303);
      res.setHeader("Location", req.getContextPath() + "/auth/login?next=" + next);
      return;
    }
    AppContext app = (AppContext) req.getServletContext().getAttribute(BaseServlet.APP_ATTRIBUTE);
    if (app == null)
      throw new BusinessException("SERVICE_UNAVAILABLE", "Ứng dụng chưa sẵn sàng.", 503);
    Map<String, Object> user;
    try {
      user = app.users().get(id.toString());
    } catch (BusinessException exception) {
      if (exception.getStatus() != 404) throw exception;
      session.invalidate();
      throw new BusinessException("AUTH_REQUIRED", "Phiên đăng nhập không còn hợp lệ.", 401);
    }
    if (user == null) {
      session.invalidate();
      throw new BusinessException("AUTH_REQUIRED", "Phiên đăng nhập không còn hợp lệ.", 401);
    }
    req.setAttribute("currentUser", user);
    chain.doFilter(req, res);
  }
}
