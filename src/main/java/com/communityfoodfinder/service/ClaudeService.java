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
        String lowerQuestion = question.toLowerCase();
        String borough = null;
        if (lowerQuestion.contains("queens") ||
            lowerQuestion.contains("皇后区")) {
            borough = "Queens";
        } else if (lowerQuestion.contains("brooklyn")||
                lowerQuestion.contains("布鲁克林")) {
            borough = "Brooklyn";
        } else if (lowerQuestion.contains("manhattan")||
                lowerQuestion.contains("曼哈顿")) {
            borough = "Manhattan";
        } else if (lowerQuestion.contains("bronx")||
                lowerQuestion.contains("布朗克斯")) {
            borough = "Bronx";
        } else if (lowerQuestion.contains("staten island")||
                lowerQuestion.contains("史坦顿岛")) {
            borough = "Staten Island";
        }

        List<FoodResource> resources;

        if (borough == null) {
            resources = List.of();
        } else {
            resources = foodResourceService.getResources(borough);
        }

        StringBuilder resourceContext = new StringBuilder();

        for (FoodResource resource : resources) {
            resourceContext.append(resource.getName())
                    .append(" - ")
                    .append(resource.getBorough())
                    .append("-")
                    .append(resource.getAddress())
                    .append(" | Type: ")
                    .append(resource.getType())
                    .append(" | Days: ")
                    .append(resource.getDays())
                    .append(" | Hours: ")
                    .append(resource.getHours())
                    .append(" | Phone: ")
                    .append(resource.getPhone())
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
        8. If any resource information is missing, blank, or null, state that it is not available. Never invent missing information.
        9. Service schedules may change. Do not claim that a resource is currently open without verified real-time information.
        10. If the user asks for specific food resources but no borough has been identified, ask which NYC borough they are looking in before recommending resources.
        11. By default, recommend up to 3 relevant resources. Keep each recommendation concise and complete.
        12. 12. Recommend only resources from the provided data，except NYC311 as an approved fallback resource. Do not claim to calculate distances or remember previous conversations.
        """;

        MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.CLAUDE_HAIKU_5_5)
                .maxTokens(2048)
                .system(systemPrompt + "\nAvailable food resources:\n"
                        + resourceContext.toString())
                .addUserMessage(question)
                .build();
        try {
            Message message = client.messages().create(params);
            System.out.println("Stop reason: " + message.stopReason());
            StringBuilder answer = new StringBuilder();

            for (ContentBlock block : message.content()) {
                if (block.isText()) {
                    answer.append(block.asText().text());
                }
            }

            return answer.toString();

        } catch (AnthropicException e) {
            System.err.println(e.getClass().getSimpleName());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI service is temporarily unavailable."
            );
        }
    }
}
