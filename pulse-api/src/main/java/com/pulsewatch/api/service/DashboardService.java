package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.DashboardOverviewDTO;
import com.pulsewatch.api.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.api.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dashboard Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {
    
    private final IncidentRepository incidentRepository;
    
    /**
     * Dashboard 개요 조회
     */
    public DashboardOverviewDTO getOverview() {
        log.debug("Getting dashboard overview");
        
        try {
            // 상태별 카운트 (모든 인덱스에서)
            long openIncidents = incidentRepository.countByStatusAcrossAllIndices(IncidentStatus.OPEN);
            long criticalIncidents = incidentRepository.countBySeverityAcrossAllIndices(Severity.CRITICAL);
            long highIncidents = incidentRepository.countBySeverityAcrossAllIndices(Severity.HIGH);
            
            // 오늘 발생한 Incident 조회
            Instant startOfDay = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant endOfDay = LocalDate.now().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            List<Incident> todayIncidents = incidentRepository.findByDetectedAtBetweenAcrossAllIndices(startOfDay, endOfDay);
            
            // Severity별 그룹화
            Map<Severity, Long> incidentsBySeverity = todayIncidents.stream()
                .collect(Collectors.groupingBy(
                    Incident::getSeverity,
                    Collectors.counting()
                ));
            
            // 서비스별 그룹화
            Map<String, Long> incidentsByService = todayIncidents.stream()
                .collect(Collectors.groupingBy(
                    Incident::getServiceId,
                    Collectors.counting()
                ));
            
            return DashboardOverviewDTO.builder()
                .openIncidents(openIncidents)
                .criticalIncidents(criticalIncidents)
                .highIncidents(highIncidents)
                .totalIncidentsToday((long) todayIncidents.size())
                .incidentsBySeverity(incidentsBySeverity)
                .incidentsByService(incidentsByService)
                .build();
        } catch (Exception e) {
            log.warn("Failed to get dashboard overview, returning empty data: {}", e.getMessage());
            // Elasticsearch 인덱스가 없거나 에러 발생 시 빈 데이터 반환
            return DashboardOverviewDTO.builder()
                .openIncidents(0L)
                .criticalIncidents(0L)
                .highIncidents(0L)
                .totalIncidentsToday(0L)
                .incidentsBySeverity(new HashMap<>())
                .incidentsByService(new HashMap<>())
                .build();
        }
    }
    
    /**
     * 서비스별 통계
     */
    public Map<String, Object> getServiceStats() {
        log.debug("Getting service statistics");
        
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 모든 Incident 조회 (최근 7일)
            Instant sevenDaysAgo = Instant.now().minusSeconds(7 * 24 * 60 * 60);
            Instant now = Instant.now();
            List<Incident> recentIncidents = incidentRepository.findByDetectedAtBetweenAcrossAllIndices(sevenDaysAgo, now);
            
            // 서비스별 통계 계산
            Map<String, Map<String, Long>> serviceStats = recentIncidents.stream()
                .collect(Collectors.groupingBy(
                    Incident::getServiceId,
                    Collectors.groupingBy(
                        incident -> incident.getSeverity().name(),
                        Collectors.counting()
                    )
                ));
            
            stats.put("serviceStats", serviceStats);
            stats.put("totalServices", serviceStats.size());
            
            return stats;
        } catch (Exception e) {
            log.warn("Failed to get service stats, returning empty data: {}", e.getMessage());
            // Elasticsearch 인덱스가 없거나 에러 발생 시 빈 데이터 반환
            Map<String, Object> stats = new HashMap<>();
            stats.put("serviceStats", new HashMap<>());
            stats.put("totalServices", 0);
            return stats;
        }
    }
}
