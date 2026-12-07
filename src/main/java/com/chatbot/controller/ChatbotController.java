package com.chatbot.controller;

import com.chatbot.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class ChatbotController {

    @Autowired
    private OpenAIService openAIService;

    @PostMapping("/getChatbotResponse")
    public ResponseEntity<Map<String, String>> getChatbotResponse(
            @RequestBody(required = false) Map<String, String> request) {

        String userMessage = request == null ? null : request.get("userMessage");
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("chatbotResponse", "Please type a question first."));
        }

        // Use OpenAI API to generate a response
        String chatbotResponse = openAIService.generateResponse(userMessage.trim());

        // Send the response back to the client
        return ResponseEntity.ok(Map.of("chatbotResponse", chatbotResponse));
    }

    // Malformed JSON: answer in the chat's format instead of Spring's default error page
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleBadJson(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("chatbotResponse", "Please type a question first."));
    }
}
