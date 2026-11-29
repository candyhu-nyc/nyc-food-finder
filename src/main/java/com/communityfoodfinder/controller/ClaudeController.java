package com.communityfoodfinder.controller;
import org.springframework.web.bind.annotation.RestController;
import com.communityfoodfinder.service.ClaudeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@RestController

public class ClaudeController {

    private final ClaudeService claudeService;

    public ClaudeController(ClaudeService claudeService) {

        this.claudeService = claudeService;
    }
    @PostMapping("/api/ask")
    public String ask(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot be empty."
            );
        }

        if (question.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question cannot exceed 500 characters."
            );
        }
        return claudeService.askClaude(question);

    }
}
