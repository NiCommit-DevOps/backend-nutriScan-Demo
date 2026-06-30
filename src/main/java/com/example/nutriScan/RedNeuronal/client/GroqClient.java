package com.example.nutriScan.RedNeuronal.client;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class GroqClient {

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String apiUrl;
    private final String model;

    public GroqClient(
            RestTemplateBuilder builder,
            @Value("${groq.api.key:}") String apiKey,
            @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}") String apiUrl,
            @Value("${groq.api.model:llama-3.1-8b-instant}") String model,
            @Value("${groq.api.timeout-seconds:20}") long timeoutSeconds) {

        this.restTemplate = builder
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .readTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    public String completar(String instrucciones, String mensaje) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Groq no está configurado. Define la variable GROQ_API_KEY");
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.2,
                "max_tokens", 500,
                "messages", List.of(
                        Map.of("role", "system", "content", instrucciones),
                        Map.of("role", "user", "content", mensaje)));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                apiUrl,
                new HttpEntity<>(body, headers),
                Map.class);

        return extraerContenido(response.getBody());
    }

    private String extraerContenido(Map<?, ?> body) {
        if (body == null || !(body.get("choices") instanceof List<?> choices)
                || choices.isEmpty()
                || !(choices.get(0) instanceof Map<?, ?> choice)
                || !(choice.get("message") instanceof Map<?, ?> message)
                || message.get("content") == null) {
            throw new IllegalStateException("Groq devolvió una respuesta sin contenido");
        }

        return message.get("content").toString().trim();
    }
}
