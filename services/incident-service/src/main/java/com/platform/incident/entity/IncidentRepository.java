package com.platform.incident.repository;

import com.platform.incident.entity.Incident;
import com.platform.incident.entity.Incident.Status;
import com.platform.incident.entity.Incident.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findByIncidentId(String incidentId);

    List<Incident> findByStatus(Status status);

    List<Incident> findBySeverity(Severity severity);

    List<Incident> findByAssignedTo(String assignedTo);

    @Query("SELECT i FROM Incident i WHERE i.status IN ('OPEN', 'IN_PROGRESS') " +
            "ORDER BY i.severity DESC, i.createdAt ASC")
    List<Incident> findActiveIncidentsByPriority();

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.status = :status")
    long countByStatus(@Param("status") Status status);

    @Query("SELECT i FROM Incident i WHERE i.createdAt BETWEEN :start AND :end")
    List<Incident> findIncidentsByDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}