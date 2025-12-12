package com.example.notification_service.service;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendSimpleEmail(String toEmail, String subject, String body) {
        try {
            System.out.println("To: " + toEmail);
            System.out.println("Subject: " + subject);
            System.out.println("Body: " + body);
            System.out.println("Email simulation completed for: " + toEmail);
        } catch (Exception e) {
            System.out.println("Error in email simulation: " + e.getMessage());
        }
    }

    public void sendAccountCreatedEmail(String email, String username) {
        String subject = "Добро пожаловать!";
        String body = "Здравствуйте, " + username + "! Ваш аккаунт на сайте наш сайт был успешно создан.";
        sendSimpleEmail(email, subject, body);
    }

    public void sendAccountDeletedEmail(String email, String username) {
        String subject = "Аккаунт удален";
        String body = "Здравствуйте, " + username + "! Ваш аккаунт был удалён.";
        sendSimpleEmail(email, subject, body);
    }
}
