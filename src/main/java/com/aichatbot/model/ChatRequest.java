package com.aichatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    
    @NotBlank(message = "Message cannot be empty")
    private String message;
    
    private String sessionId;
    
    @Builder.Default
    private String model = "gpt-3.5-turbo";
    
    @Builder.Default
    private Double temperature = 0.7;
    
    @Builder.Default
    private Integer maxTokens = 500;
}

