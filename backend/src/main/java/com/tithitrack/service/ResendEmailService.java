package com.tithitrack.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "app.email.provider", havingValue = "resend")
@Slf4j
public class ResendEmailService implements EmailService {

    private final RestClient restClient;
    private final String fromAddress;
    private final String apiKey;

    public ResendEmailService(
            @Value("${app.email.from}") String fromAddress,
            @Value("${app.email.resend-api-key}") String apiKey) {
        this.fromAddress = fromAddress;
        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .build();
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("RESEND_API_KEY is not configured");
        }
        try {
            Map<String, Object> payload = Map.of(
                    "from", fromAddress,
                    "to", List.of(to),
                    "subject", subject,
                    "html", htmlBody
            );
            restClient.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Resend email sent to={} subject='{}'", to, subject);
        } catch (RuntimeException ex) {
            log.error("Resend email failed for to={}: {}", to, ex.getMessage());
            throw new IllegalStateException("Failed to send email via Resend: " + ex.getMessage(), ex);
        }
    }
}
