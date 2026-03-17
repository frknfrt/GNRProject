package com.gnr.engine;

import com.gnr.shared.dto.SentenceDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    // Gemini 1.5 Flash (hızlı ve verimli) modelini kullanıyoruz
    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<SentenceDto> getGeneratedSentences() {
        String url = API_URL + apiKey;

        // Gemini'ye JSON formatında cevap vermesi için kesin talimat veriyoruz
        String prompt = """
            Generate 10 daily life English sentences for a language learning app (Level A1).
            Return the response strictly as a JSON array of objects.
            Each object must have "order" (int), "english" (string), and "turkish" (string) fields.
            Do not include any markdown formatting like ```json. Just the raw JSON array.
            """;

        try {
            // Gemini Request Body yapısı
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> contents = new HashMap<>();
            Map<String, Object> parts = new HashMap<>();
            parts.put("text", prompt);
            contents.put("parts", List.of(parts));
            requestBody.put("contents", List.of(contents));

            // JSON Mode yapılandırması (Opsiyonel ama önerilir)
            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("response_mime_type", "application/json");
            requestBody.put("generationConfig", generationConfig);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            // Gemini Response Parse işlemi
            JsonNode rootNode = objectMapper.readTree(response.getBody());
            String jsonText = rootNode.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();

            // Gelen string'i SentenceDto listesine çevir
            return Arrays.asList(objectMapper.readValue(jsonText, SentenceDto[].class));

        } catch (Exception e) {
            e.printStackTrace();
            return getFallbackSentences();
        }
    }

    private List<SentenceDto> getFallbackSentences() {
        return List.of(
                new SentenceDto(1, "I like learning English.", "İngilizce öğrenmeyi severim."),
                new SentenceDto(2, "This is a test sentence.", "Bu bir test cümlesidir.")
        );
    }
}