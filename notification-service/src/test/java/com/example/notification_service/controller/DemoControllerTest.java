package com.example.notification_service.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sendKafkaEvent_ValidParams_ShouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/api/demo/send-kafka-event")
                        .param("email", "test@example.com")
                        .param("operation", "CREATE")
                        .param("username", "TestUser"))
                .andExpect(status().isOk())
                .andExpect(content().string("Kafka message sent: CREATE for user test@example.com"));
    }
}
