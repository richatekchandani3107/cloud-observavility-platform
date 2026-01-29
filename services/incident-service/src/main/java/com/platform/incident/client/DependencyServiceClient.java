package com.platform.incident.client;

import com.platform.incident.dto.CreateIncidentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Slf4j
@Component
public class DependencyServiceClient {

    private final RestTemplate restTemplate;
    private final String dependencyServiceUrl;

    public DependencyServiceClient(
            RestTemplateBuilder builder,
            @Value("${dependency-service.url}") String dependencyServiceUrl) {

        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(10))
                .build();

        this.dependencyServiceUrl = dependencyServiceUrl;
    }

    public boolean validateIncident(CreateIncidentRequest request) {
        try {
            log.info("Calling dependency service for incident validation");

            String url = dependencyServiceUrl + "/api/v1/dependency/validate";

            restTemplate.postForEntity(url, request.getTitle(), String.class);

            log.info("Dependency service validation successful");
            return true;

        } catch (HttpStatusCodeException e) {
            log.error("Dependency service returned error status: {}", e.getStatusCode());

            // Treat 5xx errors as validation failure
            // 4xx errors (like rate limiting) we'll treat as acceptable
            if (e.getStatusCode().is5xxServerError()) {
                log.warn("Dependency service unavailable, failing validation");
                return false;
            }

            log.info("Dependency service returned client error, allowing incident creation");
            return true;

        } catch (RestClientException e) {
            log.error("Failed to reach dependency service", e);
            // Circuit breaker pattern: if dependency is down, still allow incident creation
            log.warn("Dependency service unreachable, allowing incident creation with warning");
            return true;
        }
    }
}