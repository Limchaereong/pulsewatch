package com.pulsewatch.api.dto;

import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Incident 상세 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentDetailDTO {
    private String incidentId;
    private String serviceId;
    private String apiName;
    private PatternType patternType;
    private Severity severity;
    private IncidentStatus status;
    private Instant detectedAt;
    private Instant resolvedAt;
    private String description;
    private Map<String, Object> triggerMetrics;
    private String assignedTo;
    private String resolution;
    private Integer escalationLevel;
}
