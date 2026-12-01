package com.fashionplatform.backend.product.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiClientService {

    private final RestClient restClient;
    private final boolean enabled;

    public AiClientService(
            @Value("${ai.service.url:http://localhost:8000}") String baseUrl,
            @Value("${ai.service.enabled:false}") boolean enabled,
            @Value("${ai.service.timeout-seconds:5}") int timeoutSeconds
    ) {
        this.enabled = enabled;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Calls FastAPI /embed/image and returns a 512-dim float array,
     * or null when AI service is disabled / unavailable.
     */
    @SuppressWarnings("unchecked")
    public float[] embedImageUrl(String imageUrl) {
        if (!enabled || imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        try {
            Map<String, Object> response = restClient.post()
                    .uri("/embed/image")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("image_url", imageUrl))
                    .retrieve()
                    .body(Map.class);

            if (response == null || !(response.get("embedding") instanceof List<?> rawList)) {
                return null;
            }
            float[] vector = new float[rawList.size()];
            for (int i = 0; i < rawList.size(); i++) {
                vector[i] = ((Number) rawList.get(i)).floatValue();
            }
            return vector;
        } catch (Exception ex) {
            log.warn("AI service /embed/image failed for {}: {}", imageUrl, ex.getMessage());
            return null;
        }
    }
}