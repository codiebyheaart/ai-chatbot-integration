import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

export const chatService = {
    sendMessage: async (message, sessionId = null, model = 'gpt-3.5-turbo') => {
        const response = await api.post('/chat', {
            message,
            sessionId,
            model,
            temperature: 0.7,
            maxTokens: 500,
        });
        return response.data;
    },

    createSession: async () => {
        const response = await api.post('/chat/session');
        return response.data;
    },

    getHistory: async (sessionId) => {
        const response = await api.get(`/chat/history/${sessionId}`);
        return response.data;
    },

    clearSession: async (sessionId) => {
        const response = await api.delete(`/chat/session/${sessionId}`);
        return response.data;
    },

    getHealth: async () => {
        const response = await api.get('/chat/health');
        return response.data;
    },

    getInfo: async () => {
        const response = await api.get('/chat/info');
        return response.data;
    },
};

export default api;
