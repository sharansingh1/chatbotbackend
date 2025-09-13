package com.example.chatbot.controller;

import com.example.chatbot.dto.ChatRequest;
import com.example.chatbot.dto.ChatResponse;
import com.example.chatbot.model.ChatMessage;
import com.example.chatbot.service.ChatService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatService chatService;

    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        try {
            logger.info("Received chat message: {}", request.getMessage());

            ChatMessage response = chatService.processMessage(
                    request.getMessage(),
                    request.getConversationId());

            ChatResponse chatResponse = ChatResponse.fromChatMessage(response);
            return ResponseEntity.ok(chatResponse);

        } catch (Exception e) {
            logger.error("Error processing chat message", e);
            ChatResponse errorResponse = new ChatResponse();
            errorResponse.setSuccess(false);
            errorResponse.setResponse("Sorry, I encountered an error processing your message.");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    @GetMapping("/history/{conversationId}")
    public ResponseEntity<List<ChatMessage>> getConversationHistory(
            @PathVariable String conversationId) {
        try {
            List<ChatMessage> history = chatService.getConversationHistory(conversationId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            logger.error("Error retrieving conversation history", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<String>> getActiveConversations() {
        try {
            List<String> conversations = chatService.getActiveConversations();
            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            logger.error("Error retrieving active conversations", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "AI Chatbot Backend"));
    }
}