
package com.ducky.booking.integration.email;

import com.ducky.booking.config.AppConfig;
import com.ducky.booking.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public final class BrevoEmailSender implements EmailSender {

    private static final String API_URL =
            "https://api.brevo.com/v3/smtp/email";

    private static final ObjectMapper JSON = new ObjectMapper();

    private final AppConfig config;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public BrevoEmailSender(AppConfig config) {
        this.config = config;
    }

    @Override
    public void sendVerification(String email, String code) {

        String apiKey = config.get("BREVO_API_KEY", "");
        String sender = config.get("BREVO_FROM", "");

        if (apiKey.isBlank() || sender.isBlank()) {
            throw new BusinessException(
                "EMAIL_NOT_CONFIGURED",
                "Chua cau hinh Brevo API.",
                503
            );
        }

        try {
            Map<String, Object> payload = Map.of(
                "sender", Map.of(
                    "name", "Ducky Court",
                    "email", sender
                ),
                "to", List.of(
                    Map.of("email", email)
                ),
                "subject", "Ducky Court - Ma xac minh email",
                "textContent",
                    "Ma xac minh cua ban: " + code
                    + "\nMa co hieu luc 10 phut."
                    + "\nKhong chia se ma nay."
            );

            String body = JSON.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(20))
                .header("api-key", apiKey)
                .header("accept", "application/json")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 201) {
                System.err.println(
                    "Brevo HTTP status: " + response.statusCode()
                );

                throw new BusinessException(
                    "EMAIL_SEND_FAILED",
                    "Brevo khong chap nhan yeu cau gui OTP.",
                    503
                );
            }

        } catch (BusinessException e) {
            throw e;

        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw new BusinessException(
                "EMAIL_SEND_FAILED",
                "Khong the gui OTP qua Brevo.",
                503
            );
        }
    }
}
