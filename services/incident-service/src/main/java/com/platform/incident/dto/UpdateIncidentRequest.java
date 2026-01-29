package com.platform.incident.dto;

import com.platform.incident.entity.Incident;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateIncidentRequest {

    private Incident.Status status;

    @Size(max = 100, message = "Assignee name cannot exceed 100 characters")
    private String assignedTo;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;
}