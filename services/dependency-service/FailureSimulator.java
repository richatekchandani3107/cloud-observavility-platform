package com.platform.dependency.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Random;

@Slf4j
@Service
public class FailureSimulator {

    @Getter
    @Setter
    private double failureRate = 0.1; // 10% default failure rate

    private final Random random = new Random();
    private final Counter simulatedFailuresCounter;

    public FailureSimulator(MeterRegistry meterRegistry) {
        this.simulatedFailuresCounter = Counter.builder("dependency.simulated.failures")
                .description("Count of simulated failures")
                .register(meterRegistry);
    }

    public void maybeSimulateFailure() {
        double roll = random.nextDouble();

        if (roll < failureRate) {
            simulatedFailuresCounter.increment();

            // Simulate different failure types
            double failureType = random.nextDouble();

            if (failureType < 0.4) {
                log.error("Simulating SERVICE_UNAVAILABLE (503)");
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Dependency temporarily unavailable");
            } else if (failureType < 0.7) {
                log.error("Simulating INTERNAL_SERVER_ERROR (500)");
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Internal processing error");
            } else {
                log.error("Simulating GATEWAY_TIMEOUT (504)");
                throw new ResponseStatusException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Dependency timeout");
            }
        }
    }
}