package com.bloodbond.service;

import java.util.concurrent.CompletableFuture;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String username;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${spring.mail.username:}") String username,
                        @Value("${bloodbond.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.username = username;
        this.fromAddress = fromAddress;
    }

    public void send(String to, String subject, String body) {
        if (username == null || username.trim().isEmpty()) {
            log.warn("Mail is not configured (set MAIL_USERNAME / MAIL_PASSWORD); skipping email to {}", to);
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
                log.info("Email sent successfully to {}", to);
            } catch (Exception e) {
                log.error("Could not send email to {}: {}", to, e.getMessage());
            }
        });
    }

    public void sendHtml(String to, String subject, String plainTextBody, String htmlBody) {
        if (username == null || username.trim().isEmpty()) {
            log.warn("Mail is not configured (set MAIL_USERNAME / MAIL_PASSWORD); skipping email to {}", to);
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
                log.info("HTML email sent successfully to {}", to);
            } catch (Exception e) {
                log.error("Could not send HTML email to {}: {}", to, e.getMessage());
            }
        });
    }
}
