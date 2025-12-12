package com.example.notification_service.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EmailServiceTest {

    @Autowired
    private EmailService emailService;

    @Test
    void sendAccountCreatedEmail_ShouldLogSuccess() {
        emailService.sendAccountCreatedEmail("test@example.com", "TestUser");
    }

    @Test
    void sendAccountDeletedEmail_ShouldLogSuccess() {
        emailService.sendAccountDeletedEmail("test@example.com", "TestUser");
    }
}
