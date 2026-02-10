package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.IncidentDTO;
import com.pulsewatch.api.dto.IncidentDetailDTO;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.api.service.IncidentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Incident REST API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
@CrossOrigin(origins = "${api.cors.allowed-origins}")
public class IncidentController {
    
    private final IncidentService incidentService;
    
    /**
     * Incident 목록 조회
     * 
     * @param page 페이지 번호 (0부터 시작)
     * @param size 페이지 크기
     * @param serviceId 서비스 ID (선택)
     * @param status Incident 상태 (선택)
     * @param severity Severity (선택)
     * @param sort 정렬 기준 (기본: detectedAt,desc)
     * @return Incident 목록
     */
    @GetMapping
    public ResponseEntity<Page<IncidentDTO>> getIncidents(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "serviceId", required = false) String serviceId,
            @RequestParam(name = "status", required = false) IncidentStatus status,
            @RequestParam(name = "severity", required = false) Severity severity,
            @RequestParam(name = "sort", defaultValue = "detectedAt,desc") String sort) {
        
        log.info("GET /api/incidents - page={}, size={}, serviceId={}, status={}, severity={}", 
            page, size, serviceId, status, severity);
        
        // 정렬 파싱
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        Page<IncidentDTO> incidents = incidentService.searchIncidents(
            serviceId, status, severity, pageable);
        
        return ResponseEntity.ok(incidents);
    }
    
    /**
     * Incident 상세 조회
     * 
     * @param id Incident ID
     * @return Incident 상세 정보
     */
    @GetMapping("/{id}")
    public ResponseEntity<IncidentDetailDTO> getIncidentDetail(@PathVariable("id") String id) {
        log.info("GET /api/incidents/{}", id);
        
        IncidentDetailDTO incident = incidentService.getIncidentDetail(id);
        
        return ResponseEntity.ok(incident);
    }
    
    /**
     * Incident 해결 처리
     * 
     * @param id Incident ID
     * @param request 해결 정보
     * @return 성공 메시지
     */
    @PostMapping("/{id}/resolve")
    public ResponseEntity<Map<String, String>> resolveIncident(
            @PathVariable("id") String id,
            @RequestBody Map<String, String> request) {
        
        log.info("POST /api/incidents/{}/resolve", id);
        
        String resolution = request.getOrDefault("resolution", "Resolved");
        
        incidentService.resolveIncident(id, resolution);
        
        return ResponseEntity.ok(Map.of(
            "message", "Incident resolved successfully",
            "incidentId", id
        ));
    }
    
    /**
     * Incident 담당자 할당
     * 
     * @param id Incident ID
     * @param request 담당자 정보
     * @return 성공 메시지
     */
    @PostMapping("/{id}/assign")
    public ResponseEntity<Map<String, String>> assignIncident(
            @PathVariable("id") String id,
            @RequestBody Map<String, String> request) {
        
        log.info("POST /api/incidents/{}/assign", id);
        
        String assignedTo = request.get("assignedTo");
        
        if (assignedTo == null || assignedTo.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "assignedTo is required"
            ));
        }
        
        incidentService.assignIncident(id, assignedTo);
        
        return ResponseEntity.ok(Map.of(
            "message", "Incident assigned successfully",
            "incidentId", id,
            "assignedTo", assignedTo
        ));
    }
}
