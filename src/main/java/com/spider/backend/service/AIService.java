
package com.spider.backend.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import tools.jackson.databind.JsonNode;

@Service
public class AIService {

    private final RestClient restClient = RestClient.create();

    private final String ollamaUrl =
            "http://localhost:11434/api/chat";

    public String generateResponse(String userMessage) {

        Map<String, Object> request = new HashMap<>();

        // Use the smaller and faster model
        request.put("model", "qwen2.5:3b");

        // Disable streaming
        request.put("stream", false);

        // Disable thinking mode
        request.put("think", false);

        // Configure model performance
        Map<String, Object> options = new HashMap<>();

        options.put("num_ctx", 2048);
        options.put("num_predict", 150);
        options.put("temperature", 0.7);

        request.put("options", options);

        // Prepare user message
        Map<String, String> message = new HashMap<>();

        message.put("role", "user");

        message.put(
                "content",
                "You are The Spider, my personal AI assistant. "
                + "Give short, clear, helpful answers. "
                + "Avoid unnecessary explanations. "
                + userMessage
        );

        request.put("messages", new Object[]{message});

        try {

            // Send request to Ollama
            JsonNode response = restClient
                    .post()
                    .uri(ollamaUrl)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                return "Sorry, I did not receive a response from Ollama.";
            }

            // Extract AI response
            String aiResponse = response
                    .path("message")
                    .path("content")
                    .stringValue();

            if (aiResponse == null || aiResponse.isBlank()) {
                return "Sorry, I couldn't generate a response.";
            }

            return aiResponse.trim();

        } catch (RestClientException e) {

            System.out.println("Ollama Error: " + e.getMessage());

            return "Sorry, Spider's AI engine is currently unavailable. "
                    + "Please check whether Ollama is running.";
        }
    }
}
