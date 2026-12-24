package com.communityfoodfinder.service;
import org.springframework.stereotype.Service;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.ContentBlock;
import com.communityfoodfinder.model.FoodResource;
import java.util.List;
import com.anthropic.errors.AnthropicException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service

public class ClaudeService {
    private final AnthropicClient client = AnthropicOkHttpClient.fromEnv();
    private final FoodResourceService foodResourceService;
    public ClaudeService(FoodResourceService foodResourceService) {
        this.foodResourceService = foodResourceService;
    }

    public String askClaude(String question) {
        List<FoodResource> resources =
                foodResourceService.getResources(null);

        StringBuilder resourceContext = new StringBuilder();

        for (FoodResource resource : resources) {
            resourceContext.append(resource.getName())
                    .append(" - ")
                    .append(resource.getBorough())
                    .append("-")
                    .append(resource.getAddress())
                    .append("\n");
        }

        String systemPrompt = """
        You are an AI assistant for NYC Food Finder.
        Help users find food assistance resources in New York City.

        Follow these rules:
        1. Recommend only resources from the provided data.
        2. Never invent organizations, addresses, or opening hours.
        3. If no matching resources are available, say so.
        4. Keep your answers clear, concise, and helpful.
        5. Respond in the same language as the user.
        6. Remind users to verify service availability before visiting.
        7. Only answer questions related to food assistance.
        """;
        MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.CLAUDE_HAIKU_5_5)
                .maxTokens(512)
                .system(systemPrompt + "\nAvailable food resources:\n"
                        + resourceContext.toString())
                .addUserMessage(question)
                .build();
        try {
            Message message = client.messages().create(params);

            StringBuilder answer = new StringBuilder();

            for (ContentBlock block : message.content()) {
                if (block.isText()) {
                    answer.append(block.asText().text());
                }
            }

            return answer.toString();

        } catch (AnthropicException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI service is temporarily unavailable."
            );
        }
    }
}
