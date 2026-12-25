package com.spider.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spider.backend.model.AgentCommand;
import com.spider.backend.model.ChatRequest;
import com.spider.backend.model.ChatResponse;
import com.spider.backend.service.AgentRouterService;
import com.spider.backend.service.AIService;
import com.spider.backend.service.AutomationService;

@RestController
@RequestMapping("/api/spider")
public class SpiderController {

    private final AIService aiService;
    private final AutomationService automationService;
    private final AgentRouterService agentRouterService;

    public SpiderController(
            AIService aiService,
            AutomationService automationService,
            AgentRouterService agentRouterService) {

        this.aiService = aiService;
        this.automationService = automationService;
        this.agentRouterService = agentRouterService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String userMessage = request.getMessage();

        // Step 1: Understand the user's command
        AgentCommand command = agentRouterService.routeCommand(userMessage);

        String action = command.getAction().toUpperCase();

        // Step 2: Execute the appropriate action
        switch (action) {

            case "OPEN_APP":

                String appResult =
                        automationService.openApplication(command.getTarget());

                return new ChatResponse(appResult);

            case "CHAT":

                // The router already generated the response.
                // No second Ollama request is needed.
                return new ChatResponse(command.getQuery());

            case "SEARCH_FILES":

                return new ChatResponse(
                        "File search feature is coming soon. "
                        + "Requested file: " + command.getTarget()
                );

            case "READ_FILE":

                return new ChatResponse(
                        "File reading feature is coming soon. "
                        + "Requested file: " + command.getTarget()
                );

            case "CREATE_FILE":

                return new ChatResponse(
                        "File creation feature is coming soon."
                );

            case "BROWSER_SEARCH":

                return new ChatResponse(
                        "Browser search feature is coming soon. "
                        + "Search query: " + command.getQuery()
                );

            case "SYSTEM_CONTROL":

                return new ChatResponse(
                        "System control feature is coming soon."
                );

            default:

                return new ChatResponse(
                        "Sorry, I don't know how to perform that action yet."
                );
        }
    }
}