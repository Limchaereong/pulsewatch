package com.pulsewatch.api.dto;

import com.pulsewatch.common.model.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Dashboard 개요 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewDTO {
    private Long openIncidents;
    private Long criticalIncidents;
    private Long highIncidents;
    private Long totalIncidentsToday;
    private Map<Severity, Long> incidentsBySeverity;
    private Map<String, Long> incidentsByService;
}
