import React from 'react';
import './MessageList.css';

const MessageList = ({ messages, isLoading, messagesEndRef }) => {
    const formatTime = (timestamp) => {
        const date = new Date(timestamp);
        return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="message-list">
            {messages.length === 0 && !isLoading && (
                <div className="empty-state">
                    <div className="empty-icon">💬</div>
                    <h3>Start a conversation</h3>
                    <p>Ask me anything! I'm here to help.</p>
                </div>
            )}

            {messages.map((message) => (
                <div
                    key={message.id}
                    className={`message ${message.role}`}
                >
                    <div className="message-avatar">
                        {message.role === 'user' ? '👤' : '🤖'}
                    </div>
                    <div className="message-content">
                        <div className="message-text">{message.content}</div>
                        <div className="message-meta">
                            <span className="message-time">{formatTime(message.timestamp)}</span>
                            {message.tokensUsed && (
                                <span className="message-tokens">
                                    {message.tokensUsed} tokens
                                </span>
                            )}
                            {message.processingTime && (
                                <span className="message-processing">
                                    {message.processingTime.toFixed(2)}s
                                </span>
                            )}
                        </div>
                    </div>
                </div>
            ))}

            {isLoading && (
                <div className="message assistant">
                    <div className="message-avatar">🤖</div>
                    <div className="message-content">
                        <div className="typing-indicator">
                            <span></span>
                            <span></span>
                            <span></span>
                        </div>
                    </div>
                </div>
            )}

            <div ref={messagesEndRef} />
        </div>
    );
};

export default MessageList;
