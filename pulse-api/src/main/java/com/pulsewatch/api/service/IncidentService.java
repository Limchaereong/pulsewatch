package com.pulsewatch.api.service;

import com.pulsewatch.api.dto.IncidentDTO;
import com.pulsewatch.api.dto.IncidentDetailDTO;
import com.pulsewatch.api.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.api.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

/**
 * Incident Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentService {
    
    private final IncidentRepository incidentRepository;
    
    /**
     * Incident 목록 조회
     */
    public Page<IncidentDTO> searchIncidents(String serviceId, 
                                            IncidentStatus status, 
                                            Severity severity,
                                            Pageable pageable) {
        log.debug("Searching incidents: serviceId={}, status={}, severity={}", 
            serviceId, status, severity);
        
        Page<Incident> incidents;
        
        if (serviceId != null && status != null && severity != null) {
            incidents = incidentRepository.findByServiceIdAndStatusAndSeverity(
                serviceId, status, severity, pageable);
        } else if (serviceId != null) {
            incidents = incidentRepository.findByServiceId(serviceId, pageable);
        } else if (status != null) {
            incidents = incidentRepository.findByStatus(status, pageable);
        } else if (severity != null) {
            incidents = incidentRepository.findBySeverity(severity, pageable);
        } else {
            incidents = incidentRepository.findAll(pageable);
        }
        
        return incidents.map(this::toDTO);
    }
    
    /**
     * Incident 상세 조회
     */
    @Cacheable(value = "incident-detail", key = "#incidentId")
    public IncidentDetailDTO getIncidentDetail(String incidentId) {
        log.debug("Getting incident detail: {}", incidentId);
        
        Optional<Incident> incident = incidentRepository.findById(incidentId);
        
        return incident.map(this::toDetailDTO)
            .orElseThrow(() -> new RuntimeException("Incident not found: " + incidentId));
    }
    
    /**
     * Incident 해결 처리
     */
    @CacheEvict(value = {"incidents", "incident-detail", "dashboard"}, allEntries = true)
    public void resolveIncident(String incidentId, String resolution) {
        log.info("Resolving incident: {}", incidentId);
        
        Optional<Incident> optionalIncident = incidentRepository.findById(incidentId);
        
        if (optionalIncident.isPresent()) {
            Incident incident = optionalIncident.get();
            incident.setStatus(IncidentStatus.RESOLVED);
            incident.setResolvedAt(Instant.now());
            incident.setResolution(resolution);
            
            incidentRepository.save(incident);
            
            log.info("Incident resolved: {}", incidentId);
        } else {
            throw new RuntimeException("Incident not found: " + incidentId);
        }
    }
    
    /**
     * Incident 담당자 할당
     */
    @CacheEvict(value = {"incidents", "incident-detail"}, allEntries = true)
    public void assignIncident(String incidentId, String assignedTo) {
        log.info("Assigning incident {} to {}", incidentId, assignedTo);
        
        Optional<Incident> optionalIncident = incidentRepository.findById(incidentId);
        
        if (optionalIncident.isPresent()) {
            Incident incident = optionalIncident.get();
            incident.setAssignedTo(assignedTo);
            incident.setStatus(IncidentStatus.IN_PROGRESS);
            
            incidentRepository.save(incident);
            
            log.info("Incident assigned: {}", incidentId);
        } else {
            throw new RuntimeException("Incident not found: " + incidentId);
        }
    }
    
    /**
     * DTO 변환
     */
    private IncidentDTO toDTO(Incident incident) {
        return IncidentDTO.builder()
            .incidentId(incident.getIncidentId())
            .serviceId(incident.getServiceId())
            .apiName(incident.getApiName())
            .patternType(incident.getPatternType())
            .severity(incident.getSeverity())
            .status(incident.getStatus())
            .detectedAt(incident.getDetectedAt())
            .resolvedAt(incident.getResolvedAt())
            .description(incident.getDescription())
            .build();
    }
    
    /**
     * 상세 DTO 변환
     */
    private IncidentDetailDTO toDetailDTO(Incident incident) {
        return IncidentDetailDTO.builder()
            .incidentId(incident.getIncidentId())
            .serviceId(incident.getServiceId())
            .apiName(incident.getApiName())
            .patternType(incident.getPatternType())
            .severity(incident.getSeverity())
            .status(incident.getStatus())
            .detectedAt(incident.getDetectedAt())
            .resolvedAt(incident.getResolvedAt())
            .description(incident.getDescription())
            .triggerMetrics(incident.getTriggerMetrics())
            .assignedTo(incident.getAssignedTo())
            .resolution(incident.getResolution())
            .escalationLevel(incident.getEscalationLevel())
            .build();
    }
}
