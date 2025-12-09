package com.demo.aichatbot.service;

import com.demo.aichatbot.model.ChatMessage;
import com.demo.aichatbot.model.ChatSession;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();
    
    public ChatSession createSession() {
        String sessionId = UUID.randomUUID().toString();
        ChatSession session = ChatSession.builder()
                .sessionId(sessionId)
                .createdAt(LocalDateTime.now())
                .lastActivity(LocalDateTime.now())
                .messages(new ArrayList<>())
                .totalTokens(0L)
                .build();
        
        sessions.put(sessionId, session);
        return session;
    }
    
    public Optional<ChatSession> getSession(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }
    
    public void addMessage(String sessionId, ChatMessage message) {
        ChatSession session = sessions.get(sessionId);
        if (session != null) {
            session.getMessages().add(message);
            session.setLastActivity(LocalDateTime.now());
            if (message.getTokenCount() != null) {
                session.setTotalTokens(session.getTotalTokens() + message.getTokenCount());
            }
        }
    }
    
    public List<ChatMessage> getConversationHistory(String sessionId) {
        ChatSession session = sessions.get(sessionId);
        return session != null ? new ArrayList<>(session.getMessages()) : Collections.emptyList();
    }
    
    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
    }
    
    public void cleanupOldSessions(int maxAgeHours) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(maxAgeHours);
        sessions.entrySet().removeIf(entry -> 
            entry.getValue().getLastActivity().isBefore(cutoff)
        );
    }
    
    public int getActiveSessionCount() {
        return sessions.size();
    }
}
