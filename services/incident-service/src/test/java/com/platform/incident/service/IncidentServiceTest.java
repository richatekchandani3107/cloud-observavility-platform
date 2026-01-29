package com.platform.incident.service;

import com.platform.incident.client.DependencyServiceClient;
import com.platform.incident.dto.CreateIncidentRequest;
import com.platform.incident.dto.IncidentResponse;
import com.platform.incident.entity.Incident;
import com.platform.incident.exception.IncidentNotFoundException;
import com.platform.incident.repository.IncidentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private DependencyServiceClient dependencyClient;

    private MeterRegistry meterRegistry;

    @InjectMocks
    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        incidentService = new IncidentService(incidentRepository, dependencyClient, meterRegistry);
    }

    @Test
    void createIncident_Success() {
        // Arrange
        CreateIncidentRequest request = CreateIncidentRequest.builder()
                .title("Test Incident")
                .description("Test Description")
                .severity(Incident.Severity.HIGH)
                .reportedBy("test@example.com")
                .build();

        Incident savedIncident = Incident.builder()
                .id(1L)
                .incidentId("INC-12345678")
                .title(request.getTitle())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .status(Incident.Status.OPEN)
                .reportedBy(request.getReportedBy())
                .build();

        when(dependencyClient.validateIncident(request)).thenReturn(true);
        when(incidentRepository.save(any(Incident.class))).thenReturn(savedIncident);

        // Act
        IncidentResponse response = incidentService.createIncident(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getIncidentId()).isEqualTo("INC-12345678");
        assertThat(response.getTitle()).isEqualTo("Test Incident");
        assertThat(response.getStatus()).isEqualTo(Incident.Status.OPEN);

        verify(dependencyClient, times(1)).validateIncident(request);
        verify(incidentRepository, times(1)).save(any(Incident.class));
    }

    @Test
    void getIncident_NotFound_ThrowsException() {
        // Arrange
        String incidentId = "INC-NOTFOUND";
        when(incidentRepository.findByIncidentId(incidentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> incidentService.getIncident(incidentId))
                .isInstanceOf(IncidentNotFoundException.class)
                .hasMessageContaining(incidentId);
    }
}