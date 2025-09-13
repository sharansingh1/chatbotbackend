package com.example.chatbot.service;

import com.example.chatbot.model.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatService {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private AIService aiService;

    // Simple in-memory storage (since we don't have Redis)
    private final Map<String, List<ChatMessage>> conversations = new HashMap<>();

    public ChatMessage processMessage(String message, String conversationId) {
        logger.debug("Processing message for conversation: {}", conversationId);

        // Create conversation ID if not provided
        if (conversationId == null || conversationId.trim().isEmpty()) {
            conversationId = UUID.randomUUID().toString();
        }

        // Create user message
        ChatMessage userMessage = new ChatMessage(conversationId, message, ChatMessage.MessageType.USER);
        saveMessage(userMessage);

        // Generate AI response
        String aiResponse = aiService.generateResponse(message);

        // Create bot response message
        ChatMessage botMessage = new ChatMessage(conversationId, message, ChatMessage.MessageType.BOT);
        botMessage.setResponse(aiResponse);
        saveMessage(botMessage);

        logger.debug("Generated response for conversation: {}", conversationId);
        return botMessage;
    }

    private void saveMessage(ChatMessage message) {
        conversations.computeIfAbsent(message.getConversationId(), k -> new ArrayList<>()).add(message);
    }

    public List<ChatMessage> getConversationHistory(String conversationId) {
        return conversations.getOrDefault(conversationId, new ArrayList<>());
    }

    public List<String> getActiveConversations() {
        return new ArrayList<>(conversations.keySet());
    }
}