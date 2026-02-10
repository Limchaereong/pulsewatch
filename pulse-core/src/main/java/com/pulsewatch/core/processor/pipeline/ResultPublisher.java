package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.core.model.WindowState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 단계 8: Result Publisher
 * 
 * 처리 결과를 외부 시스템으로 발행
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResultPublisher {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    
    /**
     * Incident 발행
     */
    public void publishIncident(Incident incident) {
        try {
            // 1. Kafka로 Incident 전송 (Alert Channel에서 소비)
            kafkaTemplate.send("pulse-incidents", incident.getIncidentId(), incident)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.debug("Incident sent to Kafka: {}", incident.getIncidentId());
                    } else {
                        log.error("Failed to send incident to Kafka: {}", incident.getIncidentId(), ex);
                    }
                });
            
            // 2. Spring Event 발행 (같은 JVM 내 Alert Channel로 전달)
            applicationEventPublisher.publishEvent(new IncidentCreatedEvent(incident));
            
            log.info("Published incident: incidentId={}, severity={}, serviceId={}, apiName={}", 
                incident.getIncidentId(), incident.getSeverity(), 
                incident.getServiceId(), incident.getApiName());
                
        } catch (Exception e) {
            log.error("Failed to publish incident: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
    }
    
    /**
     * Window State 발행
     */
    public void publishWindowState(String partitionKey, WindowState windowState) {
        try {
            // 1. Kafka로 Window State 전송 (메트릭 저장용)
            String topic = "pulse-window-states";
            kafkaTemplate.send(topic, partitionKey, windowState)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.debug("Window state sent to Kafka: {}", partitionKey);
                    } else {
                        log.error("Failed to send window state to Kafka: {}", partitionKey, ex);
                    }
                });
            
            // 2. Spring Event 발행 (실시간 메트릭 업데이트용)
            applicationEventPublisher.publishEvent(new WindowStateUpdatedEvent(partitionKey, windowState));
            
            log.debug("Published window state: partitionKey={}, totalCount={}, errorRate={:.4f}", 
                partitionKey, windowState.getTotalCount(), windowState.getErrorRate());
                
        } catch (Exception e) {
            log.error("Failed to publish window state: partitionKey={}, error={}", 
                partitionKey, e.getMessage(), e);
        }
    }
    
    /**
     * Incident 생성 이벤트
     */
    public static class IncidentCreatedEvent {
        private final Incident incident;
        
        public IncidentCreatedEvent(Incident incident) {
            this.incident = incident;
        }
        
        public Incident getIncident() {
            return incident;
        }
    }
    
    /**
     * Window State 업데이트 이벤트
     */
    public static class WindowStateUpdatedEvent {
        private final String partitionKey;
        private final WindowState windowState;
        
        public WindowStateUpdatedEvent(String partitionKey, WindowState windowState) {
            this.partitionKey = partitionKey;
            this.windowState = windowState;
        }
        
        public String getPartitionKey() {
            return partitionKey;
        }
        
        public WindowState getWindowState() {
            return windowState;
        }
    }
}