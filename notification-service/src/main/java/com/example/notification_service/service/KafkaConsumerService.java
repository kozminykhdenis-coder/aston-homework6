package com.example.notification_service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.notification_service.model.UserEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void consumeUserEvent(String message) {
        System.out.println("Received Kafka message: " + message);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(message);

            String email = jsonNode.get("email").asText();
            String operation = jsonNode.get("operation").asText();
            String username = jsonNode.get("username").asText();

            switch (operation) {
                case "CREATE":
                    emailService.sendAccountCreatedEmail(email, username);
                    break;
                case "DELETE":
                    emailService.sendAccountDeletedEmail(email, username);
                    break;
                default:
                    System.out.println("Unknown operation: " + operation);
            }
        } catch (Exception e) {
            System.out.println("Error parsing Kafka message: " + e.getMessage());
        }
    }
}