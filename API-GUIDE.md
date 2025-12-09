# API Integration Guide

Complete guide for integrating this AI chatbot into your application.

## Quick Integration

### 1. Backend Integration

Add the chatbot backend to your Spring Boot application:

```java
@RestController
@RequestMapping("/api")
public class MyController {
    
    @Autowired
    private OpenAIService chatService;
    
    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> askQuestion(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request));
    }
}
```

### 2. Frontend Integration

Use the chat widget in your React app:

```jsx
import ChatWidget from './components/ChatWidget';

function App() {
    const [sessionId, setSessionId] = useState(null);
    
    useEffect(() => {
        // Create session on mount
        fetch('/api/chat/session', { method: 'POST' })
            .then(res => res.json())
            .then(data => setSessionId(data.sessionId));
    }, []);
    
    return (
        <div>
            {sessionId && <ChatWidget sessionId={sessionId} />}
        </div>
    );
}
```

## REST API Reference

### Send Chat Message

```http
POST /api/chat
Content-Type: application/json

{
  "message": "string (required)",
  "sessionId": "string (optional)",
  "model": "string (optional, default: gpt-3.5-turbo)",
  "temperature": number (optional, default: 0.7),
  "maxTokens": number (optional, default: 500)
}
```

**Response:**
```json
{
  "sessionId": "abc-123-def",
  "message": "AI response here",
  "role": "assistant",
  "timestamp": "2024-12-09T10:30:00",
  "tokensUsed": 150,
  "model": "gpt-3.5-turbo",
  "processingTime": 1.23
}
```

### Create Session

```http
POST /api/chat/session
```

**Response:**
```json
{
  "sessionId": "abc-123-def",
  "createdAt": "2024-12-09T10:30:00"
}
```

### Get History

```http
GET /api/chat/history/{sessionId}
```

**Response:**
```json
[
  {
    "id": "msg-1",
    "sessionId": "abc-123-def",
    "role": "user",
    "content": "Hello",
    "timestamp": "2024-12-09T10:30:00",
    "tokenCount": 5
  },
  {
    "id": "msg-2",
    "sessionId": "abc-123-def",
    "role": "assistant",
    "content": "Hi! How can I help?",
    "timestamp": "2024-12-09T10:30:01",
    "tokenCount": 20
  }
]
```

## JavaScript/TypeScript Client

```typescript
class ChatClient {
    private baseUrl: string;
    private sessionId: string | null = null;
    
    constructor(baseUrl: string = 'http://localhost:8080/api/chat') {
        this.baseUrl = baseUrl;
    }
    
    async createSession(): Promise<string> {
        const response = await fetch(`${this.baseUrl}/session`, {
            method: 'POST'
        });
        const data = await response.json();
        this.sessionId = data.sessionId;
        return this.sessionId;
    }
    
    async sendMessage(message: string): Promise<ChatResponse> {
        const response = await fetch(this.baseUrl, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                message,
                sessionId: this.sessionId
            })
        });
        return response.json();
    }
    
    async getHistory(): Promise<ChatMessage[]> {
        const response = await fetch(`${this.baseUrl}/history/${this.sessionId}`);
        return response.json();
    }
}

// Usage
const client = new ChatClient();
await client.createSession();
const response = await client.sendMessage("Hello!");
console.log(response.message);
```

## Python Client

```python
import requests

class ChatClient:
    def __init__(self, base_url="http://localhost:8080/api/chat"):
        self.base_url = base_url
        self.session_id = None
    
    def create_session(self):
        response = requests.post(f"{self.base_url}/session")
        self.session_id = response.json()["sessionId"]
        return self.session_id
    
    def send_message(self, message):
        payload = {
            "message": message,
            "sessionId": self.session_id
        }
        response = requests.post(self.base_url, json=payload)
        return response.json()
    
    def get_history(self):
        response = requests.get(f"{self.base_url}/history/{self.session_id}")
        return response.json()

# Usage
client = ChatClient()
client.create_session()
response = client.send_message("Hello!")
print(response["message"])
```

## Error Handling

```javascript
try {
    const response = await chatService.sendMessage(message, sessionId);
    // Handle success
} catch (error) {
    if (error.response) {
        // Server responded with error
        switch (error.response.status) {
            case 400:
                console.error("Invalid request:", error.response.data);
                break;
            case 401:
                console.error("Authentication failed");
                break;
            case 429:
                console.error("Rate limit exceeded");
                break;
            case 500:
                console.error("Server error:", error.response.data);
                break;
        }
    } else {
        // Network error
        console.error("Network error:", error.message);
    }
}
```

## Rate Limiting

Implement rate limiting to control costs:

```java
@Component
public class RateLimiter {
    private final Map<String, Integer> requestCounts = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    
    public boolean allowRequest(String sessionId) {
        int count = requestCounts.getOrDefault(sessionId, 0);
        if (count >= MAX_REQUESTS_PER_MINUTE) {
            return false;
        }
        requestCounts.put(sessionId, count + 1);
        
        // Reset after 1 minute
        CompletableFuture.delayedExecutor(1, TimeUnit.MINUTES)
            .execute(() -> requestCounts.remove(sessionId));
        
        return true;
    }
}
```

## Webhooks (Optional)

For async processing:

```java
@PostMapping("/chat/async")
public ResponseEntity<Map<String, String>> chatAsync(@RequestBody ChatRequest request) {
    String requestId = UUID.randomUUID().toString();
    
    // Process async
    CompletableFuture.runAsync(() -> {
        ChatResponse response = openAIService.chat(request);
        // Send webhook notification
        webhookService.notify(request.getWebhookUrl(), requestId, response);
    });
    
    return ResponseEntity.accepted()
        .body(Map.of("requestId", requestId, "status", "processing"));
}
```

## Best Practices

1. **Session Management**: Create one session per conversation
2. **Error Handling**: Always handle API errors gracefully
3. **Rate Limiting**: Implement request throttling
4. **Cost Monitoring**: Track token usage
5. **Caching**: Cache common responses
6. **Timeouts**: Set reasonable API timeouts
7. **Retry Logic**: Implement exponential backoff

## Security

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/chat/**").authenticated()
                .anyRequest().permitAll()
            )
            .oauth2ResourceServer().jwt();
        
        return http.build();
    }
}
```

---

For questions or issues, open a GitHub issue or consult the main [README.md](README.md).
