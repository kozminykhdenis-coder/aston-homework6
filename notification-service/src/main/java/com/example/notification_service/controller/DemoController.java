package com.example.notification_service.controller;

import com.example.notification_service.model.UserEvent;
import com.example.notification_service.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    @Autowired(required = false)
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Autowired
    private EmailService emailService;

    @PostMapping("/send-kafka-event")
    public String sendKafkaEvent(@RequestParam String email,
                                 @RequestParam String operation,
                                 @RequestParam String username) {

        System.out.println("DemoController: Sending Kafka event");

        if (kafkaTemplate != null) {
            UserEvent event = new UserEvent(email, operation, username);
            kafkaTemplate.send("user-events", event);
            return "Kafka message sent: " + operation + " for user " + email;
        } else {
            System.out.println("Kafka not available, calling EmailService directly");
            if ("CREATE".equals(operation)) {
                emailService.sendAccountCreatedEmail(email, username);
            } else if ("DELETE".equals(operation)) {
                emailService.sendAccountDeletedEmail(email, username);
            }
            return "Email sent directly (Kafka not available): " + operation + " for user " + email;
        }
    }
}
