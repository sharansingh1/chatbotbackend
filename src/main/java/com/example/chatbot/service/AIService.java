package com.example.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class AIService {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.token}")
    private String apiToken;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AIService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public String generateResponse(String message) {
        logger.debug("Calling Groq API for message: {}", message);

        try {
            Map<String, Object> requestBody = Map.of(
                    "model", "llama-3.1-8b-instant",
                    "messages", List.of(
                            Map.of("role", "user", "content", message)),
                    "max_tokens", 150,
                    "temperature", 0.7);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            logger.debug("Request body: {}", jsonBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Authorization", "Bearer " + apiToken)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            logger.debug("API Status: {}", response.statusCode());
            logger.debug("API Response: {}", response.body());

            if (response.statusCode() == 200) {
                return parseGroqResponse(response.body());
            } else {
                logger.error("API failed with status {}: {}", response.statusCode(), response.body());
                return "Error: Unable to get AI response";
            }

        } catch (Exception e) {
            logger.error("Exception calling Groq API: {}", e.getMessage(), e);
            return "Error: API call failed";
        }
    }

    private String parseGroqResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);

            if (root.has("choices") && root.get("choices").isArray() && root.get("choices").size() > 0) {
                JsonNode firstChoice = root.get("choices").get(0);
                if (firstChoice.has("message") && firstChoice.get("message").has("content")) {
                    return firstChoice.get("message").get("content").asText().trim();
                }
            }

            logger.error("Could not parse Groq response: {}", responseBody);
            return "Error: Could not parse AI response";

        } catch (Exception e) {
            logger.error("Error parsing Groq response: {}", e.getMessage());
            return "Error: Response parsing failed";
        }
    }
}