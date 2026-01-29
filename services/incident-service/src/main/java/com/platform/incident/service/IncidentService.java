package com.platform.incident.service;

import com.platform.incident.client.DependencyServiceClient;
import com.platform.incident.dto.CreateIncidentRequest;
import com.platform.incident.dto.IncidentResponse;
import com.platform.incident.dto.UpdateIncidentRequest;
import com.platform.incident.entity.Incident;
import com.platform.incident.exception.IncidentNotFoundException;
import com.platform.incident.exception.IncidentValidationException;
import com.platform.incident.repository.IncidentRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final DependencyServiceClient dependencyClient;
    private final MeterRegistry meterRegistry;

    @Transactional
    public IncidentResponse createIncident(CreateIncidentRequest request) {
        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            log.info("Creating new incident with title: {}", request.getTitle());

            // Validate with dependency service
            boolean validated = dependencyClient.validateIncident(request);

            if (!validated) {
                Counter.builder("incident.creation.failed")
                        .tag("reason", "validation_failed")
                        .register(meterRegistry)
                        .increment();

                throw new IncidentValidationException(
                        "Incident validation failed by dependency service");
            }

            // Generate unique incident ID
            String incidentId = generateIncidentId();

            // Build and save incident
            Incident incident = Incident.builder()
                    .incidentId(incidentId)
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .severity(request.getSeverity())
                    .status(Incident.Status.OPEN)
                    .reportedBy(request.getReportedBy())
                    .build();

            Incident savedIncident = incidentRepository.save(incident);

            // Record metrics
            Counter.builder("incident.created")
                    .tag("severity", savedIncident.getSeverity().name())
                    .register(meterRegistry)
                    .increment();

            log.info("Incident created successfully: {}", savedIncident.getIncidentId());

            return mapToResponse(savedIncident);

        } catch (Exception e) {
            log.error("Failed to create incident", e);
            Counter.builder("incident.creation.errors")
                    .tag("error", e.getClass().getSimpleName())
                    .register(meterRegistry)
                    .increment();
            throw e;
        } finally {
            sample.stop(Timer.builder("incident.creation.time")
                    .description("Time taken to create incident")
                    .register(meterRegistry));
        }
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncident(String incidentId) {
        log.info("Fetching incident: {}", incidentId);

        Incident incident = incidentRepository.findByIncidentId(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        return mapToResponse(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getAllIncidents() {
        log.info("Fetching all incidents");

        List<Incident> incidents = incidentRepository.findAll();

        return incidents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getIncidentsByStatus(Incident.Status status) {
        log.info("Fetching incidents with status: {}", status);

        return incidentRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public IncidentResponse updateIncident(String incidentId, UpdateIncidentRequest request) {
        log.info("Updating incident: {}", incidentId);

        Incident incident = incidentRepository.findByIncidentId(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        // Update fields if provided
        if (request.getStatus() != null) {
            Incident.Status oldStatus = incident.getStatus();
            incident.setStatus(request.getStatus());

            // Set resolved timestamp if status changed to RESOLVED
            if (request.getStatus() == Incident.Status.RESOLVED &&
                    incident.getResolvedAt() == null) {
                incident.setResolvedAt(LocalDateTime.now());
            }

            // Record status change metric
            Counter.builder("incident.status.changed")
                    .tag("from", oldStatus.name())
                    .tag("to", request.getStatus().name())
                    .register(meterRegistry)
                    .increment();
        }

        if (request.getAssignedTo() != null) {
            incident.setAssignedTo(request.getAssignedTo());
        }

        if (request.getDescription() != null) {
            incident.setDescription(request.getDescription());
        }

        Incident updatedIncident = incidentRepository.save(incident);

        log.info("Incident updated successfully: {}", incidentId);
        return mapToResponse(updatedIncident);
    }

    @Transactional
    public void deleteIncident(String incidentId) {
        log.info("Deleting incident: {}", incidentId);

        Incident incident = incidentRepository.findByIncidentId(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        incidentRepository.delete(incident);

        Counter.builder("incident.deleted")
                .register(meterRegistry)
                .increment();

        log.info("Incident deleted: {}", incidentId);
    }

    private String generateIncidentId() {
        return "INC-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private IncidentResponse mapToResponse(Incident incident) {
        return IncidentResponse.builder()
                .incidentId(incident.getIncidentId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .reportedBy(incident.getReportedBy())
                .assignedTo(incident.getAssignedTo())
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .resolvedAt(incident.getResolvedAt())
                .build();
    }
}