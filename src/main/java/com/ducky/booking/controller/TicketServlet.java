package com.ducky.booking.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet({"/api/ticket", "/api/ticket/qr", "/api/ticket/download"})
public final class TicketServlet extends BaseServlet {
  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException, ServletException {
    Map<String, Object> ticket = app().tickets().get(uid(req), parameter(req, "id"));
    if (req.getServletPath().equals("/api/ticket")) {
      json(req, res, ticket);
      return;
    }
    res.setContentType("image/png");
    res.setHeader("Cache-Control", "private, no-store");
    if (req.getServletPath().endsWith("/download"))
      res.setHeader("Content-Disposition", "attachment; filename=\"ducky-ticket-qr.png\"");
    try {
      MatrixToImageWriter.writeToStream(
          new QRCodeWriter()
              .encode(ticket.get("token").toString(), BarcodeFormat.QR_CODE, 384, 384),
          "PNG",
          res.getOutputStream());
    } catch (WriterException exception) {
      throw new ServletException("Could not render ticket QR", exception);
    }
  }
}
