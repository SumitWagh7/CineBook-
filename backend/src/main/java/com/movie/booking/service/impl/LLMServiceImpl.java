package com.movie.booking.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movie.booking.service.LLMService;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class LLMServiceImpl implements LLMService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";

    public LLMServiceImpl() {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3500);

        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String getLLMResponse(String prompt, String systemContext) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String fullPrompt = String.format(
                    "System Context: %s\n\nUser Question: %s\n\nResponse:",
                    systemContext,
                    prompt
            );

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama3");
            requestBody.put("prompt", fullPrompt);
            requestBody.put("stream", false);

            HttpEntity<String> entity = new HttpEntity<>(
                    objectMapper.writeValueAsString(requestBody),
                    headers
            );

            ResponseEntity<String> response = restTemplate.postForEntity(OLLAMA_URL, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<?, ?> responseMap = objectMapper.readValue(response.getBody(), Map.class);
                return (String) responseMap.get("response");
            }
        } catch (Exception e) {
            System.err.println("Ollama local LLM connection failed: " + e.getMessage() + ". Executing fallback Chatbot rule-engine.");
        }
        return null;
    }
}
