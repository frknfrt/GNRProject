package com.gnr.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.gnr.shared.dto.SentenceDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class OpenAiService {

    @Value("${openai.api.key}")
    private String apiKey;

    private final String API_URL = "https://api.openai.com/v1/chat/completions";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<SentenceDto> getGeneratedSentences() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON); // Standart JSON
            headers.setBearerAuth(apiKey);

            // OpenAI JSON Mode ayarları
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-3.5-turbo-0125"); // JSON mode destekleyen versiyon

            // JSON mode aktivasyonu
            Map<String, String> responseFormat = new HashMap<>();
            responseFormat.put("type", "json_object");
            requestBody.put("response_format", responseFormat);

            String prompt = "Generate 10 daily life English sentences for a language learning app (A1 level). " +
                    "Return a JSON object with a key 'sentences' containing an array of objects " +
                    "with 'order', 'english', and 'turkish' fields.";

            requestBody.put("messages", List.of(Map.of("role", "user", "content", prompt)));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, entity, String.class);

            // JSON'dan listeyi çekme
            String content = objectMapper.readTree(response.getBody())
                    .path("choices").get(0)
                    .path("message").path("content").asText();

            // OpenAI json_object modunda bazen dış sarmalayıcı (wrapper) ekler,
            // direkt array değilse "sentences" key'ini okumalıyız:
            JsonNode rootNode = objectMapper.readTree(content);
            JsonNode sentencesNode = rootNode.has("sentences") ? rootNode.get("sentences") : rootNode;

            return Arrays.asList(objectMapper.treeToValue(sentencesNode, SentenceDto[].class));

        } catch (Exception e) {
            e.printStackTrace(); // Hatayı konsolda görmek için
            return getFallbackSentences();
        }
    }

    private List<SentenceDto> getFallbackSentences() {
        return List.of(new SentenceDto(1, "Hello", "Merhaba"));
    }
}