package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.ResourceNotFoundException;
import com.buddyfinder.classmate.domain.ResourceProvider;
import com.buddyfinder.classmate.domain.StudyResource;
import com.buddyfinder.classmate.domain.UpstreamUnavailableException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

// Adapter translates Open Library's JSON contract into the domain model.
@Component
public class OpenLibraryAdapter implements ResourceProvider {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public OpenLibraryAdapter(RestTemplateBuilder builder,
                              @Value("${app.open-library.base-url}") String baseUrl,
                              @Value("${app.open-library.connect-timeout-ms}") long connectTimeout,
                              @Value("${app.open-library.read-timeout-ms}") long readTimeout) {
        this.baseUrl = baseUrl;
        this.restTemplate = builder.requestFactory(() -> {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
            factory.setReadTimeout(Duration.ofMillis(readTimeout));
            return factory;
        }).build();
    }

    @Override
    public StudyResource findResource(String subject) {
        try {
            String searchQuery = recommendedSearchQuery(subject);
            ResponseEntity<JsonNode> apiResponse = restTemplate.getForEntity(
                    baseUrl + "?q={subject}&limit=1", JsonNode.class, searchQuery);
            JsonNode response = apiResponse.getBody();
            JsonNode docs = response == null ? null : response.path("docs");
            if (docs == null || !docs.isArray() || docs.isEmpty()) throw new ResourceNotFoundException(subject);
            String title = docs.get(0).path("title").asText("");
            if (title.isBlank()) throw new ResourceNotFoundException(subject);
            return new StudyResource(title);
        } catch (ResourceNotFoundException exception) { throw exception; }
        catch (Exception exception) { throw new UpstreamUnavailableException(exception); }
    }

    private String recommendedSearchQuery(String subject) {
        return switch (subject.trim().toLowerCase()) {
            case "computer science" -> "Clean Code Robert C. Martin";
            case "mathematics" -> "The Joy of x Steven Strogatz";
            case "biology" -> "Campbell Biology";
            default -> subject;
        };
    }
}
