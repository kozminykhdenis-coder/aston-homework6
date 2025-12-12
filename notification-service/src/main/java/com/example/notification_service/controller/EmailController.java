package com.example.notification_service.controller;

import com.example.notification_service.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/test")
    public String sendTestEmail(@RequestParam String email) {
        emailService.sendSimpleEmail(email, "Test Email", "This is a test email from our service!");
        return "Test email sent to: " + email;
    }

    @PostMapping("/welcome")
    public String sendWelcomeEmail(@RequestParam String email, @RequestParam String username) {
        emailService.sendAccountCreatedEmail(email, username);
        return "Welcome email sent to: " + email;
    }

    @PostMapping("/goodbye")
    public String sendGoodbyeEmail(@RequestParam String email, @RequestParam String username) {
        emailService.sendAccountDeletedEmail(email, username);
        return "Goodbye email sent to: " + email;
    }
}