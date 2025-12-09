# AI Chatbot Integration Demo

A complete Spring Boot + React application demonstrating OpenAI ChatGPT integration with session management, conversation history, and API logging.

## 🤖 Overview

This project showcases professional AI chatbot integration suitable for customer service, support systems, or any conversational AI application. Built with production-ready patterns including session management, error handling, and comprehensive logging.

## ✨ Features

- ✅ **OpenAI GPT Integration** - Uses GPT-3.5-turbo (upgradable to GPT-4)
- ✅ **Session Management** - Maintains conversation context
- ✅ **Conversation History** - Stores and retrieves chat history
- ✅ **Token Tracking** - Monitors API usage and costs
- ✅ **API Logging** - Comprehensive request/response logging
- ✅ **Prompt Engineering** - Optimized system prompts
- ✅ **Modern UI** - Beautiful React interface with animations
- ✅ **CORS Enabled** - Ready for production deployment

## 🏗️ Architecture

```
Frontend (React + Vite)  →  Backend (Spring Boot)  →  OpenAI API
     ↓                            ↓
  Chat UI                  Session Management
  API Client               Request Logging
  State Management         Token Tracking
```

## 🚀 Quick Start

### Prerequisites

- Java 17+ 
- Node.js 18+
- Maven
- OpenAI API Key ([Get one here](https://platform.openai.com/api-keys))

### Backend Setup

```bash
# Navigate to project root
cd demo2-ai-chatbot

# Set your OpenAI API key
export OPENAI_API_KEY=your-api-key-here
# Or on Windows:
set OPENAI_API_KEY=your-api-key-here

# Build and run
mvn clean install
mvn spring-boot:run
```

Backend will start on `http://localhost:8080`

### Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

Frontend will start on `http://localhost:3000`

## 📡 API Endpoints

### Chat Operations

```http
POST /api/chat
Content-Type: application/json

{
  "message": "Hello, how can you help me?",
  "sessionId": "optional-session-id",
  "model": "gpt-3.5-turbo",
  "temperature": 0.7,
  "maxTokens": 500
}
```

### Session Management

- `POST /api/chat/session` - Create new session
- `GET /api/chat/history/{sessionId}` - Get conversation history
- `DELETE /api/chat/session/{sessionId}` - Clear session

### Health & Info

- `GET /api/chat/health` - Health check
- `GET /api/chat/info` - API information

## 🎨 Frontend Components

- **App.jsx** - Main application wrapper
- **ChatWidget.jsx** - Chat interface container
- **MessageList.jsx** - Message display with animations
- **ChatInput.jsx** - Message input with keyboard support

## 🔧 Configuration

### Environment Variables

Create `.env` file in backend root:

```env
OPENAI_API_KEY=sk-your-api-key-here
```

### Application Properties

Edit `src/main/resources/application.yml`:

```yaml
openai:
  api:
    key: ${OPENAI_API_KEY}
    timeout: 60

server:
  port: 8080
```

## 💡 Prompt Engineering

The system uses a carefully crafted prompt:

```
You are a helpful, friendly, and professional AI assistant.
You provide clear, concise, and accurate responses.
You're knowledgeable about technology, business, and general topics.
You maintain context throughout the conversation.
```

Customize in `OpenAIService.java` → `SYSTEM_PROMPT`

## 📊 Token Usage & Costs

### Cost Estimation

| Model | Cost per 1K tokens | Average Response Cost |
|-------|-------------------|----------------------|
| GPT-3.5-turbo | $0.002 | ~$0.001-0.003 |
| GPT-4 | $0.06 | ~$0.03-0.09 |

**Monthly estimates** (1000 conversations/month):
- GPT-3.5: ~$3-5/month
- GPT-4: ~$60-90/month

## 🎯 Use Cases

1. **Customer Support** - Automated first-line support
2. **FAQ Bot** - Answer common questions
3. **Sales Assistant** - Product recommendations
4. **Technical Support** - Troubleshooting help
5. **Content Assistant** - Writing and editing help

## 🔐 Security Considerations

- ✅ API keys stored in environment variables
- ✅ CORS configured for specific origins
- ✅ Input validation on all endpoints
- ✅ No sensitive data logged

**Production Tips**:
- Use secrets management (AWS Secrets Manager, Azure Key Vault)
- Implement rate limiting
- Add authentication/authorization
- Monitor API usage and costs

## 📚 Documentation

- [API Integration Guide](API-GUIDE.md)
- [Prompt Engineering](PROMPT-ENGINEERING.md)
- [Example Conversations](EXAMPLE-CONVERSATIONS.md)

## 🛠️ Technology Stack

**Backend**:
- Spring Boot 3.2.0
- Java 17
- OpenAI Java Client
- Lombok
- Maven

**Frontend**:
- React 18
- Vite
- Axios
- CSS3 with animations

## 🚢 Deployment

### Docker Deployment

```bash
# Build backend
mvn clean package

# Build frontend
cd frontend && npm run build

# Run with Docker Compose
docker-compose up -d
```

### Cloud Deployment

- **AWS**: Deploy on Elastic Beanstalk or ECS
- **Azure**: Deploy on App Service
- **Heroku**: Use Heroku buildpacks

## 📈 Monitoring

The application logs:
- All chat requests/responses
- Token usage per session
- Processing times
- Error tracking

View logs:
```bash
tail -f logs/application.log
```

## 🧪 Testing

```bash
# Backend tests
mvn test

# API testing with curl
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Hello!"}'
```

## 📝 License

MIT License - Use freely for your projects!

## 🤝 Contributing

This is a demo project for portfolio purposes. Feel free to fork and customize!

---

Built with ❤️ using Spring Boot & React | Powered by OpenAI GPT
