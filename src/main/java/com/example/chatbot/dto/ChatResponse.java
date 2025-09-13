package com.example.chatbot.dto;

import com.example.chatbot.model.ChatMessage;

public class ChatResponse {
    private String conversationId;
    private String message;
    private String response;
    private String timestamp;
    private boolean success;

    public ChatResponse() {
    }

    public ChatResponse(String conversationId, String message, String response, String timestamp) {
        this.conversationId = conversationId;
        this.message = message;
        this.response = response;
        this.timestamp = timestamp;
        this.success = true;
    }

    public static ChatResponse fromChatMessage(ChatMessage chatMessage) {
        return new ChatResponse(
                chatMessage.getConversationId(),
                chatMessage.getMessage(),
                chatMessage.getResponse(),
                chatMessage.getTimestamp().toString());
    }

    // Getters and setters
    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}