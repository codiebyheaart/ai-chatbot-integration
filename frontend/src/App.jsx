import React, { useState, useEffect } from 'react';
import { chatService } from './services/api';
import ChatWidget from './components/ChatWidget';
import './App.css';

function App() {
    const [sessionId, setSessionId] = useState(null);
    const [appInfo, setAppInfo] = useState(null);

    useEffect(() => {
        // Initialize session and get app info
        const initialize = async () => {
            try {
                const session = await chatService.createSession();
                setSessionId(session.sessionId);

                const info = await chatService.getInfo();
                setAppInfo(info);
            } catch (error) {
                console.error('Failed to initialize:', error);
            }
        };

        initialize();
    }, []);

    const handleNewSession = async () => {
        try {
            const session = await chatService.createSession();
            setSessionId(session.sessionId);
        } catch (error) {
            console.error('Failed to create session:', error);
        }
    };

    return (
        <div className="app">
            <header className="app-header">
                <div className="header-content">
                    <h1>🤖 AI Chatbot Demo</h1>
                    <p>
                        {appInfo ? appInfo.description : 'Loading...'}
                    </p>
                </div>
                <button onClick={handleNewSession} className="new-chat-btn">
                    ✨ New Chat
                </button>
            </header>

            <main className="app-main">
                {sessionId ? (
                    <ChatWidget sessionId={sessionId} />
                ) : (
                    <div className="loading">Initializing chat...</div>
                )}
            </main>

            <footer className="app-footer">
                <p>
                    Powered by OpenAI GPT • Built with Spring Boot & React
                </p>
                {appInfo && (
                    <p className="version">v{appInfo.version}</p>
                )}
            </footer>
        </div>
    );
}

export default App;
