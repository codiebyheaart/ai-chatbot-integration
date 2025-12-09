package com.demo.aichatbot.service;

import com.demo.aichatbot.model.ChatMessage;
import com.demo.aichatbot.model.ChatRequest;
import com.demo.aichatbot.model.ChatResponse;
import com.demo.aichatbot.util.ApiLogger;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OpenAIService {

    private final OpenAiService openAiService;
    private final SessionService sessionService;
    private final ApiLogger apiLogger;

    // System prompt for the AI chatbot
    private static final String SYSTEM_PROMPT = 
        "You are a helpful, friendly, and professional AI assistant. " +
        "You provide clear, concise, and accurate responses. " +
        "You're knowledgeable about technology, business, and general topics. " +
        "You maintain context throughout the conversation and ask clarifying questions when needed. " +
        "If you don't know something, you admit it honestly.";

    public ChatResponse chat(ChatRequest request) {
        long startTime = System.currentTimeMillis();
        
        // Get or create session
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionService.getSession(sessionId).isEmpty()) {
            sessionId = sessionService.createSession().getSessionId();
            apiLogger.logSessionActivity("Created", sessionId);
        }
        
        apiLogger.logRequest(sessionId, request);

        try {
            // Build conversation history
            List<com.theokanning.openai.completion.chat.ChatMessage> messages = buildConversationHistory(sessionId, request.getMessage());

            // Create OpenAI request
            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(request.getModel())
                    .messages(messages)
                    .temperature(request.getTemperature())
                    .maxTokens(request.getMaxTokens())
                    .build();

            // Call OpenAI API
            ChatCompletionResult result = openAiService.createChatCompletion(completionRequest);
            
            // Extract response
            String assistantMessage = result.getChoices().get(0).getMessage().getContent();
            long tokensUsed = result.getUsage().getTotalTokens();

            // Save user message
            ChatMessage userMsg = ChatMessage.builder()
                    .id(UUID.randomUUID().toString())
                    .sessionId(sessionId)
                    .role("user")
                    .content(request.getMessage())
                    .timestamp(LocalDateTime.now())
                    .tokenCount(result.getUsage().getPromptTokens())
                    .build();
            sessionService.addMessage(sessionId, userMsg);

            // Save assistant message
            ChatMessage assistantMsg = ChatMessage.builder()
                    .id(UUID.randomUUID().toString())
                    .sessionId(sessionId)
                    .role("assistant")
                    .content(assistantMessage)
                    .timestamp(LocalDateTime.now())
                    .tokenCount(result.getUsage().getCompletionTokens())
                    .build();
            sessionService.addMessage(sessionId, assistantMsg);

            // Calculate processing time
            double processingTime = (System.currentTimeMillis() - startTime) / 1000.0;

            // Build response
            ChatResponse response = ChatResponse.builder()
                    .sessionId(sessionId)
                    .message(assistantMessage)
                    .role("assistant")
                    .timestamp(LocalDateTime.now())
                    .tokensUsed(tokensUsed)
                    .model(request.getModel())
                    .processingTime(processingTime)
                    .build();

            apiLogger.logResponse(response);
            apiLogger.logTokenUsage(sessionId, tokensUsed, 
                sessionService.getSession(sessionId).get().getTotalTokens());

            return response;

        } catch (Exception e) {
            apiLogger.logError(sessionId, e.getMessage());
            throw new RuntimeException("Error processing chat request: " + e.getMessage(), e);
        }
    }

    private List<com.theokanning.openai.completion.chat.ChatMessage> buildConversationHistory(
            String sessionId, String currentMessage) {
        
        List<com.theokanning.openai.completion.chat.ChatMessage> messages = new ArrayList<>();
        
        // Add system prompt
        messages.add(new com.theokanning.openai.completion.chat.ChatMessage(
                ChatMessageRole.SYSTEM.value(), SYSTEM_PROMPT));
        
        // Add conversation history (last 10 messages to manage token usage)
        List<ChatMessage> history = sessionService.getConversationHistory(sessionId);
        int startIndex = Math.max(0, history.size() - 10);
        
        for (int i = startIndex; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            messages.add(new com.theokanning.openai.completion.chat.ChatMessage(
                    msg.getRole(), msg.getContent()));
        }
        
        // Add current message
        messages.add(new com.theokanning.openai.completion.chat.ChatMessage(
                ChatMessageRole.USER.value(), currentMessage));
        
        return messages;
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return sessionService.getConversationHistory(sessionId);
    }

    public void clearHistory(String sessionId) {
        sessionService.clearSession(sessionId);
        apiLogger.logSessionActivity("Cleared", sessionId);
    }
}
