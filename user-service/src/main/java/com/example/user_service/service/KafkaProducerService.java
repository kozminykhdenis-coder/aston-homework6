package com.example.user_service.service;

import com.example.user_service.model.UserEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, UserEvent> kafkaTemplate;

    public void sendUserEvent(String email, String operation, String username) {
        UserEvent event = new UserEvent(email, operation, username);
        kafkaTemplate.send("user-events", event);
        System.out.println("Sent Kafka event: " + operation + " for user " + email);
    }
}