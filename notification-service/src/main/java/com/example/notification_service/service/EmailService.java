package com.example.notification_service.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @CircuitBreaker(name = "emailService", fallbackMethod = "sendEmailFallback")
    public void sendEmail(String to, String subject, String text) {
        log.info("Sending email to: {}, subject: {}", to, subject);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);

        log.info("Email sent successfully to: {}", to);
    }

    private void sendEmailFallback(String to, String subject, String text, Throwable t) {
        log.error("Fallback for sendEmail to: {}, error: {}", to, t.getMessage());
        throw new RuntimeException("Email service is temporarily unavailable");
    }

    @CircuitBreaker(name = "emailService", fallbackMethod = "sendWelcomeEmailFallback")
    public void sendWelcomeEmail(String email) {
        String subject = "Добро пожаловать!";
        String text = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
        sendEmail(email, subject, text);
    }

    private void sendWelcomeEmailFallback(String email, Throwable t) {
        log.error("Fallback for sendWelcomeEmail to: {}, error: {}", email, t.getMessage());
        throw new RuntimeException("Unable to send welcome email");
    }

    @CircuitBreaker(name = "emailService", fallbackMethod = "sendDeletionEmailFallback")
    public void sendDeletionEmail(String email) {
        String subject = "Ваш аккаунт был удален";
        String text = "Здравствуйте! Ваш аккаунт был удалён.";
        sendEmail(email, subject, text);
    }

    private void sendDeletionEmailFallback(String email, Throwable t) {
        log.error("Fallback for sendDeletionEmail to: {}, error: {}", email, t.getMessage());
        throw new RuntimeException("Unable to send deletion email");
    }
}
