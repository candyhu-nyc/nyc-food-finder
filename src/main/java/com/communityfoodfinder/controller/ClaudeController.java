package com.communityfoodfinder.controller;
import org.springframework.web.bind.annotation.RestController;
import com.communityfoodfinder.service.ClaudeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.communityfoodfinder.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;

@RestController

public class ClaudeController {

    private final ClaudeService claudeService;
    private final RateLimitService rateLimitService;

    public ClaudeController(ClaudeService claudeService,
                            RateLimitService rateLimitService) {
        this.claudeService = claudeService;
        this.rateLimitService = rateLimitService;
    }
    @PostMapping("/api/ask")
    public String ask(@RequestBody Map<String, String> request,
                      HttpServletRequest httpRequest) {
        String question = request.get("question");
        String ipAddress = httpRequest.getHeader("X-Real-IP");

        if (ipAddress == null || ipAddress.isBlank()) {
            ipAddress = httpRequest.getRemoteAddr();
        }

        System.out.println("Rate limit IP: " + ipAddress);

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

        if (!rateLimitService.isAllowed(ipAddress)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many requests. Please try again later."
            );
        }
        return claudeService.askClaude(question);

    }
}
