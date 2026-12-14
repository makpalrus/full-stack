package org.example.quadlingo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class TutorService {
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${quadlingo.openai.api-key:}")
    private String apiKey;

    @Value("${quadlingo.openai.model:gpt-4.1-mini}")
    private String model;

    public TutorService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String ask(String question) {
        if (question == null || question.isBlank()) throw new IllegalArgumentException("Enter your question.");
        if (question.length() > 1000) throw new IllegalArgumentException("Your question must be 1,000 characters or fewer.");
        return generate("You are QuadLingo, a patient Kazakh language tutor for English-speaking beginners. " +
                "Explain in clear, simple English. Include Kazakh words in Kazakh Cyrillic, and add a simple pronunciation guide when useful. " +
                "Correct mistakes gently, give one short example, and keep the answer under 180 words. Do not claim to be human.", question, 350);
    }

    public String practice(String scenario, String learnerMessage, List<DialogueTurn> history) {
        Map<String, String> scenarios = Map.of(
                "shop", "a small shop in Kazakhstan; you are the shopkeeper and the learner is buying something",
                "airport", "an airport in Kazakhstan; you are an airport employee and the learner is asking for help",
                "cafe", "a cafe in Kazakhstan; you are the server and the learner is ordering food and a drink",
                "introductions", "a friendly first meeting; you and the learner are introducing yourselves");
        String setting = scenarios.get(scenario);
        if (setting == null) throw new IllegalArgumentException("Choose one of the available conversation scenarios.");
        if (learnerMessage == null || learnerMessage.isBlank()) throw new IllegalArgumentException("Write a short reply in Kazakh or English.");
        if (learnerMessage.length() > 500) throw new IllegalArgumentException("Your reply must be 500 characters or fewer.");

        StringBuilder input = new StringBuilder("Scenario: ").append(setting).append("\nConversation so far:\n");
        if (history != null) for (DialogueTurn turn : history.stream().skip(Math.max(0, history.size() - 8L)).toList())
            input.append(turn.speaker()).append(": ").append(turn.text()).append('\n');
        input.append("Learner's new reply: ").append(learnerMessage);
        String instructions = "Run a short, beginner-friendly Kazakh role-play for an English-speaking learner. " +
                "Reply first as the other person, using natural Kazakh Cyrillic and at most two short sentences. " +
                "Then add a separate line beginning 'English:' with the meaning, and a line beginning 'Tip:' that gently corrects one important learner mistake or gives a useful phrase. " +
                "Keep the role-play moving by ending with one simple question in Kazakh. Keep the whole answer under 100 words.";
        return generate(instructions, input.toString(), 240);
    }

    private String generate(String instructions, String input, int maxOutputTokens) {
        if (apiKey == null || apiKey.isBlank())
            throw new IllegalStateException("The AI tutor is not configured yet. Add OPENAI_API_KEY to your .env file.");

        try {
            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("model", model);
            payload.put("instructions", instructions);
            payload.put("input", input);
            payload.put("max_output_tokens", maxOutputTokens);

            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.openai.com/v1/responses"))
                    .timeout(Duration.ofSeconds(35))
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                if (response.statusCode() == 401) throw new IllegalStateException("The OpenAI API key is invalid or inactive.");
                if (response.statusCode() == 429) throw new IllegalStateException("The OpenAI request limit or account balance has been reached.");
                throw new IllegalStateException("OpenAI could not complete the request (HTTP " + response.statusCode() + ").");
            }
            JsonNode root = objectMapper.readTree(response.body());
            for (JsonNode item : root.path("output")) {
                for (JsonNode content : item.path("content")) {
                    if ("output_text".equals(content.path("type").asText())) {
                        String text = content.path("text").asText();
                        if (!text.isBlank()) return text;
                    }
                }
            }
            throw new IllegalStateException("The AI tutor returned no answer. Please try again.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The request was interrupted. Please try again.");
        } catch (IOException e) {
            throw new IllegalStateException("Could not connect to OpenAI. Check the server's internet connection.");
        }
    }
}
