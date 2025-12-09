package com.aichatbot.controller;

import com.aichatbot.model.ChatMessage;
import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.service.OpenAIService;
import com.aichatbot.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {

    private final OpenAIService openAIService;
    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = openAIService.chat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getHistory(@PathVariable String sessionId) {
        List<ChatMessage> history = openAIService.getHistory(sessionId);
        return ResponseEntity.ok(history);
    }

    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, String>> clearSession(@PathVariable String sessionId) {
        openAIService.clearHistory(sessionId);
        return ResponseEntity.ok(Map.of(
            "message", "Session cleared successfully",
            "sessionId", sessionId
        ));
    }

    @PostMapping("/session")
    public ResponseEntity<Map<String, String>> createSession() {
        var session = sessionService.createSession();
        return ResponseEntity.ok(Map.of(
            "sessionId", session.getSessionId(),
            "createdAt", session.getCreatedAt().toString()
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "AI Chatbot API",
            "timestamp", LocalDateTime.now(),
            "activeSessions", sessionService.getActiveSessionCount()
        ));
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
            "name", "AI Chatbot Integration Demo",
            "version", "1.0.0",
            "description", "Spring Boot application with OpenAI GPT integration",
            "features", List.of(
                "Session management",
                "Conversation history",
                "Token tracking",
                "API logging",
                "Prompt engineering"
            ),
            "supportedModels", List.of(
                "gpt-3.5-turbo",
                "gpt-4",
                "gpt-4-turbo"
            )
        ));
    }
}

