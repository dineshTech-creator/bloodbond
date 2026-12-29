package com.bloodbond.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;
    private final String username;
    private final String fromAddress;
    private final String fromName;
    private final String brevoApiKey;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username:}") String username,
                        @Value("${bloodbond.mail.from}") String fromAddress,
                        @Value("${bloodbond.mail.from-name:BloodBond}") String fromName,
                        @Value("${bloodbond.mail.brevo-api-key:}") String brevoApiKey) {
        this.mailSender = mailSender;
        this.username = username;
        this.fromAddress = fromAddress;
        this.fromName = fromName;
        this.brevoApiKey = brevoApiKey;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.restTemplate = new RestTemplate(factory);
    }

    public void send(String to, String subject, String body) {
        if (hasBrevoKey()) {
            CompletableFuture.runAsync(() -> sendViaBrevo(to, subject, body, null));
            return;
        }
        if (!hasSmtpUser()) {
            log.warn("Mail is not configured (set BREVO_API_KEY or MAIL_USERNAME / MAIL_PASSWORD); skipping email to {}", to);
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromAddress);
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body);
                mailSender.send(message);
                log.info("SMTP email sent successfully to {}", to);
            } catch (Exception e) {
                log.error("Could not send SMTP email to {}: {}", to, e.getMessage());
            }
        });
    }

    public void sendHtml(String to, String subject, String plainTextBody, String htmlBody) {
        if (hasBrevoKey()) {
            CompletableFuture.runAsync(() -> sendViaBrevo(to, subject, plainTextBody, htmlBody));
            return;
        }
        if (!hasSmtpUser()) {
            log.warn("Mail is not configured (set BREVO_API_KEY or MAIL_USERNAME / MAIL_PASSWORD); skipping email to {}", to);
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                MimeMessage mimeMessage = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
                helper.setFrom(fromAddress);
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(plainTextBody, htmlBody);
                mailSender.send(mimeMessage);
                log.info("SMTP HTML email sent successfully to {}", to);
            } catch (Exception e) {
                log.error("Could not send SMTP HTML email to {}: {}", to, e.getMessage());
            }
        });
    }

    private void sendViaBrevo(String to, String subject, String plainTextBody, String htmlBody) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            headers.set("api-key", brevoApiKey.trim());

            Map<String, Object> sender = parseSender();

            Map<String, Object> recipient = new LinkedHashMap<>();
            recipient.put("email", to);

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sender", sender);
            payload.put("to", Collections.singletonList(recipient));
            payload.put("subject", subject);
            if (plainTextBody != null && !plainTextBody.trim().isEmpty()) {
                payload.put("textContent", plainTextBody);
            }
            if (htmlBody != null && !htmlBody.trim().isEmpty()) {
                payload.put("htmlContent", htmlBody);
            }

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(BREVO_API_URL, request, String.class);
            log.info("Brevo email sent to {} (status {}): {}", to, response.getStatusCodeValue(), response.getBody());
        } catch (RestClientResponseException e) {
            log.error("Brevo API error sending email to {} (status {}): {}",
                    to, e.getRawStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Could not send Brevo email to {}: {}", to, e.getMessage());
        }
    }

    private Map<String, Object> parseSender() {
        String raw = fromAddress == null ? "" : fromAddress.trim();
        String name = (fromName == null || fromName.trim().isEmpty()) ? "BloodBond" : fromName.trim();
        String email = raw;

        int lt = raw.indexOf('<');
        int gt = raw.indexOf('>');
        if (lt >= 0 && gt > lt) {
            String parsedName = raw.substring(0, lt).trim();
            if (!parsedName.isEmpty()) {
                name = parsedName;
            }
            email = raw.substring(lt + 1, gt).trim();
        }

        Map<String, Object> sender = new LinkedHashMap<>();
        sender.put("name", name);
        sender.put("email", email);
        return sender;
    }

    private boolean hasBrevoKey() {
        return brevoApiKey != null && !brevoApiKey.trim().isEmpty();
    }

    private boolean hasSmtpUser() {
        return username != null && !username.trim().isEmpty();
    }
}
