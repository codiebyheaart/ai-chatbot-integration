import React, { useState, useRef, useEffect } from 'react';
import { chatService } from '../services/api';
import MessageList from './MessageList';
import ChatInput from './ChatInput';
import './ChatWidget.css';

const ChatWidget = ({ sessionId }) => {
    const [messages, setMessages] = useState([]);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);
    const messagesEndRef = useRef(null);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    const handleSendMessage = async (messageText) => {
        if (!messageText.trim()) return;

        // Add user message to UI
        const userMessage = {
            id: Date.now().toString(),
            role: 'user',
            content: messageText,
            timestamp: new Date().toISOString(),
        };
        setMessages((prev) => [...prev, userMessage]);

        setIsLoading(true);
        setError(null);

        try {
            // Send to backend
            const response = await chatService.sendMessage(messageText, sessionId);

            // Add assistant response
            const assistantMessage = {
                id: Date.now().toString() + '_assistant',
                role: 'assistant',
                content: response.message,
                timestamp: response.timestamp,
                tokensUsed: response.tokensUsed,
                processingTime: response.processingTime,
            };

            setMessages((prev) => [...prev, assistantMessage]);
        } catch (err) {
            setError('Failed to get response. Please try again.');
            console.error('Chat error:', err);
        } finally {
            setIsLoading(false);
        }
    };

    const handleClearChat = async () => {
        if (window.confirm('Are you sure you want to clear this chat?')) {
            try {
                await chatService.clearSession(sessionId);
                setMessages([]);
                setError(null);
            } catch (err) {
                setError('Failed to clear chat.');
                console.error('Clear error:', err);
            }
        }
    };

    return (
        <div className="chat-widget">
            <div className="chat-header">
                <div className="chat-info">
                    <span className="chat-title">AI Assistant</span>
                    <span className="session-id">Session: {sessionId.substring(0, 8)}...</span>
                </div>
                <button onClick={handleClearChat} className="clear-btn" title="Clear chat">
                    🗑️
                </button>
            </div>

            <MessageList
                messages={messages}
                isLoading={isLoading}
                messagesEndRef={messagesEndRef}
            />

            {error && (
                <div className="error-message">
                    ⚠️ {error}
                </div>
            )}

            <ChatInput
                onSendMessage={handleSendMessage}
                disabled={isLoading}
            />
        </div>
    );
};

export default ChatWidget;
