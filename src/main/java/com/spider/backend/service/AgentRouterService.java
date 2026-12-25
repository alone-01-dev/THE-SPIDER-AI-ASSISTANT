package com.spider.backend.service;

import org.springframework.stereotype.Service;

import com.spider.backend.model.AgentCommand;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class AgentRouterService {

    private final AIService aiService;
    private final ObjectMapper objectMapper;

    public AgentRouterService(AIService aiService, ObjectMapper objectMapper) {
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public AgentCommand routeCommand(String userMessage) {

        String prompt = """
                You are THE SPIDER, an intelligent personal AI assistant.

                Your job is to understand the user's request and return
                ONLY valid JSON.

                JSON format:
                {
                    "action": "ACTION_NAME",
                    "target": "application or file name",
                    "query": "response or additional details"
                }

                AVAILABLE ACTIONS:

                1. OPEN_APP
                   Used to open desktop applications.

                2. SEARCH_FILES
                   Used to search for files on the computer.

                3. READ_FILE
                   Used to read a file.

                4. CREATE_FILE
                   Used to create a new file.

                5. BROWSER_SEARCH
                   Used to search the internet.

                6. SYSTEM_CONTROL
                   Used for system operations.

                7. CHAT
                   Used for normal conversations.

                IMPORTANT RULES:

                - Return ONLY JSON.
                - Do not use Markdown.
                - Do not include explanations outside JSON.
                - For normal conversations, generate the actual helpful
                  answer inside the query field.
                - Do not simply repeat the user's message.
                - For OPEN_APP, provide the exact application name in target.
                - For unused fields, return an empty string.

                EXAMPLES:

                User: Hello Spider

                {
                    "action": "CHAT",
                    "target": "",
                    "query": "Hello! I am The Spider. How can I help you?"
                }

                User: How are you?

                {
                    "action": "CHAT",
                    "target": "",
                    "query": "I'm doing great! Ready to help you."
                }

                User: Open Notepad

                {
                    "action": "OPEN_APP",
                    "target": "Notepad",
                    "query": ""
                }

                User: Please open Calculator

                {
                    "action": "OPEN_APP",
                    "target": "Calculator",
                    "query": ""
                }

                User: Find my resume

                {
                    "action": "SEARCH_FILES",
                    "target": "resume",
                    "query": ""
                }

                User: Search Java tutorials

                {
                    "action": "BROWSER_SEARCH",
                    "target": "",
                    "query": "Java tutorials"
                }

                USER REQUEST:
                """ + userMessage;

        try {

            String aiResponse = aiService.generateResponse(prompt);

            // Remove Markdown formatting if the AI adds it
            aiResponse = aiResponse
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            JsonNode jsonNode = objectMapper.readTree(aiResponse);

            String action = jsonNode.path("action").stringValue();
            String target = jsonNode.path("target").stringValue();
            String query = jsonNode.path("query").stringValue();

            return new AgentCommand(action, target, query);

        } catch (Exception e) {

            System.out.println("Router Error: " + e.getMessage());

            // Fallback to normal chat
            return new AgentCommand(
                    "CHAT",
                    "",
                    "Sorry, I couldn't understand that request. Please try again."
            );
        }
    }
}