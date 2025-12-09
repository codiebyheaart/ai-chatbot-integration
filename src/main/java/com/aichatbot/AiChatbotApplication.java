package com.aichatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AiChatbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiChatbotApplication.class, args);
        System.out.println("🤖 AI Chatbot application started successfully!");
        System.out.println("📊 API Documentation: http://localhost:8080/api/health");
    }
}

