package com.demo.aichatbot.util;

import com.demo.aichatbot.model.ChatRequest;
import com.demo.aichatbot.model.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class ApiLogger {

    public void logRequest(String sessionId, ChatRequest request) {
        log.info("📨 Chat Request - Session: {} | Model: {} | Temp: {} | MaxTokens: {}", 
                sessionId, 
                request.getModel(), 
                request.getTemperature(), 
                request.getMaxTokens());
        log.debug("Message: {}", request.getMessage());
    }

    public void logResponse(ChatResponse response) {
        log.info("✅ Chat Response - Session: {} | Tokens: {} | Time: {}s | Model: {}", 
                response.getSessionId(), 
                response.getTokensUsed(), 
                String.format("%.2f", response.getProcessingTime()),
                response.getModel());
        log.debug("Response: {}", response.getMessage());
    }

    public void logError(String sessionId, String error) {
        log.error("❌ Chat Error - Session: {} | Error: {}", sessionId, error);
    }

    public void logTokenUsage(String sessionId, long tokens, long totalTokens) {
        log.info("🔢 Token Usage - Session: {} | Current: {} | Total: {}", 
                sessionId, tokens, totalTokens);
    }

    public void logSessionActivity(String action, String sessionId) {
        log.info("🔄 Session {} - ID: {} | Timestamp: {}", 
                action, sessionId, LocalDateTime.now());
    }
}
