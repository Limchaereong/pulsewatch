package com.pulsewatch.api.websocket;

import com.pulsewatch.api.dto.DashboardOverviewDTO;
import com.pulsewatch.api.dto.IncidentDTO;
import com.pulsewatch.api.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * WebSocket 알림 전송자
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketNotifier {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final DashboardService dashboardService;
    
    /**
     * 새로운 Incident 알림
     */
    public void notifyNewIncident(IncidentDTO incident) {
        log.debug("Sending new incident notification: {}", incident.getIncidentId());
        
        WebSocketMessage message = WebSocketMessage.builder()
            .type("NEW_INCIDENT")
            .data(incident)
            .timestamp(Instant.now())
            .build();
        
        messagingTemplate.convertAndSend("/topic/incidents", message);
    }
    
    /**
     * Incident 해결 알림
     */
    public void notifyIncidentResolved(String incidentId) {
        log.debug("Sending incident resolved notification: {}", incidentId);
        
        WebSocketMessage message = WebSocketMessage.builder()
            .type("INCIDENT_RESOLVED")
            .data(Map.of("incidentId", incidentId))
            .timestamp(Instant.now())
            .build();
        
        messagingTemplate.convertAndSend("/topic/incidents", message);
    }
    
    /**
     * Incident 상태 변경 알림
     */
    public void notifyIncidentStatusChanged(String incidentId, String status) {
        log.debug("Sending incident status changed notification: {} -> {}", incidentId, status);
        
        WebSocketMessage message = WebSocketMessage.builder()
            .type("INCIDENT_STATUS_CHANGED")
            .data(Map.of(
                "incidentId", incidentId,
                "status", status
            ))
            .timestamp(Instant.now())
            .build();
        
        messagingTemplate.convertAndSend("/topic/incidents", message);
    }
    
    /**
     * Dashboard 메트릭 업데이트 (30초마다)
     */
    @Scheduled(fixedRate = 30000)
    public void sendDashboardUpdate() {
        try {
            log.debug("Sending dashboard update");
            
            DashboardOverviewDTO overview = dashboardService.getOverview();
            
            WebSocketMessage message = WebSocketMessage.builder()
                .type("DASHBOARD_UPDATE")
                .data(overview)
                .timestamp(Instant.now())
                .build();
            
            messagingTemplate.convertAndSend("/topic/dashboard", message);
            
        } catch (Exception e) {
            log.error("Failed to send dashboard update", e);
        }
    }
    
    /**
     * Heartbeat (30초마다)
     */
    @Scheduled(fixedRate = 30000)
    public void sendHeartbeat() {
        WebSocketMessage message = WebSocketMessage.builder()
            .type("HEARTBEAT")
            .data(Map.of("status", "alive"))
            .timestamp(Instant.now())
            .build();
        
        messagingTemplate.convertAndSend("/topic/heartbeat", message);
    }
}
