package com.movie.booking.controller;

import com.movie.booking.dto.ChatRequest;
import com.movie.booking.dto.ChatResponse;
import com.movie.booking.entity.Movie;
import com.movie.booking.entity.User;
import com.movie.booking.repository.UserRepository;
import com.movie.booking.service.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;
    private final UserRepository userRepository;

    public AIController(AIService aiService, UserRepository userRepository) {
        this.aiService = aiService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated.");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User profile not found."));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Movie>> getRecommendations() {
        try {
            User user = getAuthenticatedUser();
            List<Movie> recommendations = aiService.getRecommendations(user);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/chatbot")
    public ResponseEntity<?> chatbot(@RequestBody ChatRequest request) {
        try {
            User user = getAuthenticatedUser();
            String responseText = aiService.getChatbotResponse(user, request.getMessage());
            return ResponseEntity.ok(new ChatResponse(responseText));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
