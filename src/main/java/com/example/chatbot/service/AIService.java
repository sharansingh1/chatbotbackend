package com.example.chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AIService {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);

    public String generateResponse(String message) {
        // Simple smart responses for demo
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("hello") || lowerMessage.contains("hi")) {
            return "Hello! How can I help you today?";
        } else if (lowerMessage.contains("how are you")) {
            return "I'm doing well, thank you! How can I assist you?";
        } else if (lowerMessage.contains("bye") || lowerMessage.contains("goodbye")) {
            return "Goodbye! Have a great day!";
        } else if (lowerMessage.contains("thank")) {
            return "You're welcome! Is there anything else I can help with?";
        } else if (lowerMessage.contains("help")) {
            return "I'm here to help! What would you like to know?";
        } else if (lowerMessage.contains("java")) {
            return "Java is a great programming language! What specifically about Java interests you?";
        } else if (lowerMessage.contains("spring")) {
            return "Spring Boot makes Java development much easier! Are you working on a Spring project?";
        } else {
            return "That's interesting! Tell me more about that.";
        }
    }
}