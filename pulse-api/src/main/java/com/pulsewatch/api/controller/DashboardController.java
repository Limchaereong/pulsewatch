package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.DashboardOverviewDTO;
import com.pulsewatch.api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Dashboard REST API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "${api.cors.allowed-origins}")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    /**
     * Dashboard 개요 조회
     * 
     * @return Dashboard 개요 정보
     */
    @GetMapping("/overview")
    public ResponseEntity<DashboardOverviewDTO> getOverview() {
        log.info("GET /api/dashboard/overview");
        
        DashboardOverviewDTO overview = dashboardService.getOverview();
        
        return ResponseEntity.ok(overview);
    }
    
    /**
     * 서비스별 통계 조회
     * 
     * @return 서비스별 통계
     */
    @GetMapping("/service-stats")
    public ResponseEntity<Map<String, Object>> getServiceStats() {
        log.info("GET /api/dashboard/service-stats");
        
        Map<String, Object> stats = dashboardService.getServiceStats();
        
        return ResponseEntity.ok(stats);
    }
}
