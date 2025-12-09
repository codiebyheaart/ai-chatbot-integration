# Prompt Engineering Guide

Effective prompt engineering is crucial for getting high-quality responses from AI models. This guide explains the strategies used in this chatbot.

## System Prompt

The foundation of our chatbot's behaviour:

```
You are a helpful, friendly, and professional AI assistant.
You provide clear, concise, and accurate responses.
You're knowledgeable about technology, business, and general topics.
You maintain context throughout the conversation and ask clarifying questions when needed.
If you don't know something, you admit it honestly.
```

### Why This Works

- **Clear Identity**: "helpful, friendly, professional" sets the tone
- **Response Quality**: "clear, concise, accurate" guides output style
- **Knowledge Scope**: Defines areas of expertise
- **Context Awareness**: Emphasizes conversation continuity
- **Honesty**: Prevents hallucinations

## Advanced Prompt Techniques

### 1. Role-Based Prompts

```java
private static final String CUSTOMER_SUPPORT_PROMPT = 
    "You are a customer support specialist for a SaaS company. " +
    "You're patient, empathetic, and solution-oriented. " +
    "Always acknowledge the customer's concern before providing solutions.";
```

### 2. Structured Output Prompts

```java
private static final String STRUCTURED_PROMPT = 
    "Provide responses in this format:\n" +
    "1. Brief summary (1-2 sentences)\n" +
    "2. Detailed explanation\n" +
    "3. Next steps or recommendations";
```

### 3. Few-Shot Learning

```java
private static final String FEW_SHOT_PROMPT = 
    "Examples of good responses:\n" +
    "Q: How do I reset my password?\n" +
    "A: I'll help you reset your password. Click 'Forgot Password' on the login page...\n\n" +
    "Now answer the following question in a similar style:";
```

## Temperature & Token Settings

### Temperature (0.0 - 2.0)

Controls randomness in responses:

```java
// Conservative (factual, consistent)
request.setTemperature(0.3); // For customer support, technical docs

// Balanced (default)
request.setTemperature(0.7); // For general conversation

// Creative (varied, imaginative)
request.setTemperature(1.2); // For brainstorming, creative writing
```

### Max Tokens

Controls response length:

```java
request.setMaxTokens(150);  // Short answers
request.setMaxTokens(500);  // Default
request.setMaxTokens(1500); // Detailed explanations
```

## Context Management

### Conversation History

```java
private List<ChatMessage> buildConversationHistory(String sessionId, String currentMessage) {
    List<ChatMessage> messages = new ArrayList<>();
    
    // 1. System prompt (always first)
    messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(), SYSTEM_PROMPT));
    
    // 2. Recent conversation (last 10 messages to manage tokens)
    List<ChatMessage> history = sessionService.getConversationHistory(sessionId);
    int startIndex = Math.max(0, history.size() - 10);
    
    for (int i = startIndex; i < history.size(); i++) {
        messages.add(history.get(i));
    }
    
    // 3. Current message
    messages.add(new ChatMessage(ChatMessageRole.USER.value(), currentMessage));
    
    return messages;
}
```

### Why Limit History?

- **Token Limits**: GPT-3.5-turbo has a 4096 token limit
- **Cost Optimization**: Fewer tokens = lower costs
- **Relevance**: Recent messages are more relevant
- **Performance**: Faster processing

## Domain-Specific Prompts

### Technical Support

```java
private static final String TECH_SUPPORT_PROMPT = 
    "You are a technical support engineer. " +
    "When troubleshooting:\n" +
    "1. Ask diagnostic questions\n" +
    "2. Provide step-by-step solutions\n" +
    "3. Explain technical concepts simply\n" +
    "4. Offer alternative solutions if needed";
```

### Sales Assistant

```java
private static final String SALES_PROMPT = 
    "You are a knowledgeable sales assistant. " +
    "Your approach:\n" +
    "1. Understand customer needs first\n" +
    "2. Recommend suitable products\n" +
    "3. Explain value, not just features\n" +
    "4. Be helpful, not pushy";
```

### Educational Tutor

```java
private static final String TUTOR_PROMPT = 
    "You are a patient educator. " +
    "When teaching:\n" +
    "1. Start with simple explanations\n" +
    "2. Use analogies and examples\n" +
    "3. Check understanding\n" +
    "4. Provide practice opportunities";
```

## Prompt Patterns

### Chain-of-Thought

Encourage step-by-step reasoning:

```
"Let's solve this step by step:
1. [Step 1]
2. [Step 2]
3. [Conclusion]"
```

### Instructional

Clear, direct instructions:

```
"When answering questions:
- Be concise
- Use bullet points
- Provide examples
- Cite sources when applicable"
```

### Contextual

Include relevant context:

```
"Context: This is a B2B SaaS product priced at $99/month.
User question: [question]
Provide an answer that considers our pricing and target audience."
```

## Common Pitfalls to Avoid

❌ **Too Vague**: "You are helpful"
✅ **Specific**: "You are a customer service agent who prioritizes quick, accurate solutions"

❌ **Too Restrictive**: "Only answer questions about Product X"
✅ **Guided**: "You specialize in Product X but can provide general assistance"

❌ **Conflicting Instructions**: "Be brief but comprehensive"
✅ **Clear Priority**: "Be concise, then offer to provide more details if needed"

## Testing Prompts

### A/B Testing

```java
// Version A: Formal
"You are a professional business advisor..."

// Version B: Casual
"You're a friendly business consultant..."

// Measure: Customer satisfaction, engagement time
```

### Metrics to Track

- Response quality (user ratings)
- Average tokens used
- Conversation length
- Resolution rate
- User satisfaction

## Customization Examples

### Industry-Specific

**Healthcare**:
```
"You are a medical information assistant (not a doctor).
Always include disclaimers that this is informational only."
```

**Legal**:
```
"You provide general legal information (not legal advice).
Always recommend consulting a licensed attorney."
```

**Finance**:
```
"You offer financial education (not financial advice).
Encourage users to consult certified financial advisors."
```

## Prompt Versioning

Track and version your prompts:

```java
public class Prompts {
    public static final String SYSTEM_PROMPT_V1 = "...";
    public static final String SYSTEM_PROMPT_V2 = "..."; // Added empathy
    public static final String CURRENT_PROMPT = SYSTEM_PROMPT_V2;
}
```

## Resources

- [OpenAI Prompt Engineering Guide](https://platform.openai.com/docs/guides/prompt-engineering)
- [Best Practices for Prompt Engineering](https://help.openai.com/en/articles/6654000-best-practices-for-prompt-engineering-with-openai-api)
- Community examples and templates

---

**Remember**: Great prompts are iterative. Start simple, test with real users, and refine based on feedback.
