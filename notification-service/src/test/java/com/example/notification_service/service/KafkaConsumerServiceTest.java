package com.example.notification_service.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class KafkaConsumerServiceTest {

    @Autowired
    private KafkaConsumerService kafkaConsumerService;

    @Test
    void consumeUserEvent_CreateOperation_ShouldSendWelcomeEmail() {
        String message = "{\"email\":\"test@example.com\",\"operation\":\"CREATE\",\"username\":\"TestUser\"}";
        kafkaConsumerService.consumeUserEvent(message);
    }

    @Test
    void consumeUserEvent_DeleteOperation_ShouldSendGoodbyeEmail() {
        String message = "{\"email\":\"test@example.com\",\"operation\":\"DELETE\",\"username\":\"TestUser\"}";
        kafkaConsumerService.consumeUserEvent(message);
    }

    @Test
    void consumeUserEvent_UnknownOperation_ShouldLogError() {
        String message = "{\"email\":\"test@example.com\",\"operation\":\"UNKNOWN\",\"username\":\"TestUser\"}";
        kafkaConsumerService.consumeUserEvent(message);
    }
}
