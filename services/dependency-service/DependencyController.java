package com.platform.dependency.controller;

import com.platform.dependency.model.DependencyResponse;
import com.platform.dependency.model.HealthStatus;
import com.platform.dependency.service.FailureSimulator;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/dependency")
@RequiredArgsConstructor
public class DependencyController {

    private final FailureSimulator failureSimulator;

    @GetMapping("/health")
    @Timed(value = "dependency.health.check", description = "Time taken to check dependency health")
    public ResponseEntity<HealthStatus> healthCheck() {
        log.info("Health check requested");
        return ResponseEntity.ok(HealthStatus.builder()
                .status("healthy")
                .timestamp(LocalDateTime.now())
                .service("dependency-service")
                .build());
    }

    @PostMapping("/validate")
    @Timed(value = "dependency.validate", description = "Time taken to validate request")
    public ResponseEntity<DependencyResponse> validate(@RequestBody String requestData) {
        String traceId = UUID.randomUUID().toString();
        log.info("Validate request received. TraceId: {}", traceId);

        // Simulate failure scenarios
        failureSimulator.maybeSimulateFailure();

        DependencyResponse response = DependencyResponse.builder()
                .validated(true)
                .message("Request validated successfully")
                .traceId(traceId)
                .timestamp(LocalDateTime.now())
                .build();

        log.info("Validation successful. TraceId: {}", traceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/slow")
    @Timed(value = "dependency.slow.operation", description = "Intentionally slow operation")
    public ResponseEntity<DependencyResponse> slowOperation(
            @RequestParam(defaultValue = "2000") long delayMs) {

        String traceId = UUID.randomUUID().toString();
        log.warn("Slow operation requested with {}ms delay. TraceId: {}", delayMs, traceId);

        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Slow operation interrupted", e);
        }

        return ResponseEntity.ok(DependencyResponse.builder()
                .validated(true)
                .message(String.format("Completed after %dms delay", delayMs))
                .traceId(traceId)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/config/failure-rate")
    public ResponseEntity<String> setFailureRate(@RequestParam double rate) {
        if (rate < 0 || rate > 1.0) {
            return ResponseEntity.badRequest().body("Failure rate must be between 0 and 1.0");
        }
        failureSimulator.setFailureRate(rate);
        log.info("Failure rate set to: {}", rate);
        return ResponseEntity.ok(String.format("Failure rate updated to %.2f", rate));
    }

    @GetMapping("/config/failure-rate")
    public ResponseEntity<Double> getFailureRate() {
        return ResponseEntity.ok(failureSimulator.getFailureRate());
    }
}