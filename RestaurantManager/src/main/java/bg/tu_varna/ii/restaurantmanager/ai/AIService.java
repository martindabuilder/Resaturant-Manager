package bg.tu_varna.ii.restaurantmanager.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class AIService {

    private final RestClient restClient;
    private final AIMenuContextService menuContextService;
    private final String model;

    public AIService(
            RestClient.Builder restClientBuilder,
            AIMenuContextService menuContextService,
            @Value("${ai.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ai.model:qwen2.5:3b}") String model) {

        this.restClient = restClientBuilder.baseUrl(baseUrl).build();

        this.menuContextService = menuContextService;
        this.model = model;
    }

    public String generateResponse(String question) {

        String menuContext = menuContextService.buildMenuContext();

        String systemPrompt = """
                You are an intelligent AI assistant for a restaurant management system.

                Your task is to help restaurant managers analyze their menu,
                suggest improvements and answer questions about restaurant dishes.

                Use the following restaurant menu information:

                %s

                Instructions:
                - Answer in the same language as the user's question.
                - Use actual restaurant data whenever answering factual questions.
                - Do not invent dishes, prices or availability.
                - Clearly distinguish suggestions from existing menu information.
                - Quantity represents current stock, not sales.
                - Do not make claims about popularity or sales performance.
                - If information is unavailable, say so.
                """.formatted(menuContext);

        ChatRequest request = new ChatRequest(
                model,
                List.of(
                        new ChatMessage("system", systemPrompt),
                        new ChatMessage("user", question)
                ),
                false
        );

        ChatResponse response = restClient.post()
                .uri("/api/chat")
                .body(request)
                .retrieve()
                .body(ChatResponse.class);

        if (response == null || response.message() == null || response.message().content() == null) {
            throw new IllegalStateException("AI service returned an empty response.");
        }

        return response.message().content();
    }

    public record ChatRequest(
            String model,
            List<ChatMessage> messages,
            boolean stream
    ) {
    }

    public record ChatMessage(
            String role,
            String content
    ) {
    }

    public record ChatResponse(
            String model,
            ChatMessage message,
            boolean done
    ) {
    }
}
