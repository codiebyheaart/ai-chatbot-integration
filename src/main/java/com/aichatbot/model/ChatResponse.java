package com.demo.aichatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String sessionId;
    private String message;
    private String role;
    private LocalDateTime timestamp;
    private Long tokensUsed;
    private String model;
    private Double processingTime; // in seconds
}
