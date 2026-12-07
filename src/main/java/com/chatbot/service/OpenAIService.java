package com.chatbot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OpenAIService {

    private static final String SYSTEM_PROMPT =
            "You are a helpful assistant that answers software development questions "
            + "clearly and concisely, using short lists or examples where they help.";

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.base-url}")
    private String baseUrl;

    @Value("${openai.model}")
    private String model;

    // 150 (the lab's value) cut answers off mid-sentence
    @Value("${openai.max-tokens}")
    private int maxTokens;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;

    public OpenAIService() {
        // Timeouts so a stuck request can't hang forever (the default is to wait forever)
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);  // ms
        factory.setReadTimeout(60_000);     // ms
        this.restTemplate = new RestTemplate(new BufferingClientHttpRequestFactory(factory));
    }

    public String generateResponse(String userMessage) {
        return generateResponse(userMessage, new ArrayList<>());
    }

    @SuppressWarnings("unchecked")
    public String generateResponse(String userMessage, List<Map<String, String>> conversationHistory) {
        // Build headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey == null ? "" : apiKey);

        // Build messages array: system prompt + history + the new question
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT));
        messages.addAll(conversationHistory);
        messages.add(Map.of("role", "user", "content", userMessage));

        // Build request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        String endpoint = baseUrl.replaceAll("/+$", "") + "/chat/completions";

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(endpoint, HttpMethod.POST, entity, String.class);
            String body = response.getBody();

            // Check if response is valid JSON before parsing
            if (body == null || !body.trim().startsWith("{")) {
                System.err.println("OpenAI API returned non-JSON response (" + response.getStatusCode() + "): " + body);
                return "Sorry, the AI service sent an unexpected reply. Please try again.";
            }

            Map<String, Object> responseData = objectMapper.readValue(body, Map.class);

            if (responseData.get("choices") instanceof List) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseData.get("choices");
                if (!choices.isEmpty() && choices.get(0).get("message") instanceof Map) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    Object content = message.get("content");
                    if (content instanceof String && !((String) content).isEmpty()) {
                        System.out.println("Response from OpenAI API: " + message);
                        return (String) content;
                    }
                }
            }

            String apiError = extractErrorMessage(body);
            if (apiError != null) {
                System.err.println("OpenAI API error: " + apiError);
                return "Sorry, the AI service returned an error: " + apiError;
            }

            System.err.println("Error: No valid response from OpenAI API: " + body);
            return "Sorry, I couldn't understand that.";

        } catch (HttpStatusCodeException e) {
            // 4xx and 5xx: show OpenAI's own message (e.g. "Incorrect API key provided")
            String body = e.getResponseBodyAsString();
            System.err.println("OpenAI API error (" + e.getStatusCode() + "): " + body);
            String apiError = extractErrorMessage(body);
            return "Sorry, the AI service returned an error: "
                    + (apiError != null ? apiError : e.getStatusCode().toString());
        } catch (ResourceAccessException e) {
            // Network problems: unreachable host, timeout, TLS failure
            System.err.println("Could not reach the OpenAI API: " + e.getMessage());
            return "Sorry, I couldn't reach the AI service. Please try again.";
        } catch (Exception e) {
            System.err.println("Error calling OpenAI API: " + e.getMessage());
            e.printStackTrace();
            return "Sorry, something went wrong while contacting the AI service.";
        }
    }

    /** Returns error.message from an OpenAI error JSON body, or null if there isn't one. */
    @SuppressWarnings("unchecked")
    private String extractErrorMessage(String body) {
        try {
            if (body == null || !body.trim().startsWith("{")) {
                return null;
            }
            Map<String, Object> data = objectMapper.readValue(body, Map.class);
            if (data.get("error") instanceof Map) {
                Object msg = ((Map<String, Object>) data.get("error")).get("message");
                return msg instanceof String ? (String) msg : null;
            }
        } catch (Exception ignored) {
            // not JSON: fall through
        }
        return null;
    }
}
