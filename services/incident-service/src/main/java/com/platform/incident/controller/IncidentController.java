package com.platform.incident.controller;

import com.platform.incident.dto.CreateIncidentRequest;
import com.platform.incident.dto.IncidentResponse;
import com.platform.incident.dto.UpdateIncidentRequest;
import com.platform.incident.entity.Incident;
import com.platform.incident.service.IncidentService;
import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    @Timed(value = "incident.create.http", description = "Time to handle create incident HTTP request")
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody CreateIncidentRequest request) {

        log.info("POST /api/v1/incidents - Creating new incident");
        IncidentResponse response = incidentService.createIncident(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{incidentId}")
    @Timed(value = "incident.get.http", description = "Time to handle get incident HTTP request")
    public ResponseEntity<IncidentResponse> getIncident(@PathVariable String incidentId) {
        log.info("GET /api/v1/incidents/{}", incidentId);
        IncidentResponse response = incidentService.getIncident(incidentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Timed(value = "incident.list.http", description = "Time to handle list incidents HTTP request")
    public ResponseEntity<List<IncidentResponse>> listIncidents(
            @RequestParam(required = false) Incident.Status status) {

        log.info("GET /api/v1/incidents - Listing incidents, status filter: {}", status);

        List<IncidentResponse> incidents = status != null
                ? incidentService.getIncidentsByStatus(status)
                : incidentService.getAllIncidents();

        return ResponseEntity.ok(incidents);
    }

    @PutMapping("/{incidentId}")
    @Timed(value = "incident.update.http", description = "Time to handle update incident HTTP request")
    public ResponseEntity<IncidentResponse> updateIncident(
            @PathVariable String incidentId,
            @Valid @RequestBody UpdateIncidentRequest request) {

        log.info("PUT /api/v1/incidents/{}", incidentId);
        IncidentResponse response = incidentService.updateIncident(incidentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{incidentId}")
    @Timed(value = "incident.delete.http", description = "Time to handle delete incident HTTP request")
    public ResponseEntity<Void> deleteIncident(@PathVariable String incidentId) {
        log.info("DELETE /api/v1/incidents/{}", incidentId);
        incidentService.deleteIncident(incidentId);
        return ResponseEntity.noContent().build();
    }
}