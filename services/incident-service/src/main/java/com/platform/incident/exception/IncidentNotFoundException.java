package com.platform.incident.exception;

public class IncidentNotFoundException extends RuntimeException {

    public IncidentNotFoundException(String incidentId) {
        super(String.format("Incident not found with ID: %s", incidentId));
    }
}