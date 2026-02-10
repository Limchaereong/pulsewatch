package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.core.incident.IncidentManager;
import com.pulsewatch.core.model.DetectedPattern;
import com.pulsewatch.core.model.WindowState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 단계 7: Incident Decision Maker
 * 
 * 감지된 패턴을 기반으로 Incident 생성 여부 결정
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncidentDecisionMaker {
    
    private final IncidentManager incidentManager;
    
    /**
     * Incident 생성 (중복 관리 포함)
     */
    public Incident createIncident(String partitionKey, WindowState windowState, DetectedPattern pattern) {
        // False Positive 방지 (신뢰도 기반)
        if (pattern.getConfidence() < 0.7) {
            log.debug("Low confidence pattern, skipping incident creation: confidence={}", pattern.getConfidence());
            return null;
        }
        
        // Incident 생성
        Severity severity = calculateSeverity(windowState, pattern);
        
        Incident newIncident = Incident.builder()
            .serviceId(extractServiceId(partitionKey))
            .apiName(extractApiName(partitionKey))
            .patternType(pattern.getPatternType())
            .severity(severity)
            .status(IncidentStatus.OPEN)
            .detectedAt(pattern.getDetectedAt())
            .description(buildDescription(pattern, windowState))
            .triggerMetrics(buildTriggerMetrics(windowState, pattern))
            .build();
        
        // IncidentManager를 통해 처리 (중복 체크 및 관리)
        Incident processedIncident = incidentManager.processIncident(newIncident);
        
        // 새로 생성된 Incident만 반환 (업데이트된 것은 null 반환)
        if (incidentManager.isNewIncident(processedIncident)) {
            log.info("New incident created: id={}, severity={}, pattern={}, serviceId={}, apiName={}", 
                processedIncident.getIncidentId(), severity, pattern.getPatternType(), 
                processedIncident.getServiceId(), processedIncident.getApiName());
            return processedIncident;
        } else {
            log.debug("Incident updated: id={}, count={}", 
                processedIncident.getIncidentId(), processedIncident.getOccurrenceCount());
            return null; // 업데이트된 Incident는 Kafka로 전송하지 않음
        }
    }
    
    /**
     * Incident ID 생성
     */
    private String generateIncidentId() {
        return "INC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 심각도 계산
     */
    private Severity calculateSeverity(WindowState state, DetectedPattern pattern) {
        double errorRate = state.getErrorRate();
        double avgLatency = state.getAvgLatency();
        double confidence = pattern.getConfidence();
        
        // 에러율 기반 심각도
        if (errorRate > 0.1 || avgLatency > 5000) { // 10% 이상 에러 또는 5초 이상 레이턴시
            return Severity.CRITICAL;
        } else if (errorRate > 0.05 || avgLatency > 2000) { // 5% 이상 에러 또는 2초 이상 레이턴시
            return Severity.HIGH;
        } else if (errorRate > 0.02 || avgLatency > 1000) { // 2% 이상 에러 또는 1초 이상 레이턴시
            return Severity.MEDIUM;
        } else {
            return Severity.LOW;
        }
    }
    
    /**
     * ServiceId 추출
     */
    private String extractServiceId(String partitionKey) {
        // partitionKey 형식: "serviceId:apiName"
        String[] parts = partitionKey.split(":", 2);
        return parts.length > 0 ? parts[0] : "unknown";
    }
    
    /**
     * API 이름 추출
     */
    private String extractApiName(String partitionKey) {
        // partitionKey 형식: "serviceId:apiName"
        String[] parts = partitionKey.split(":", 2);
        return parts.length > 1 ? parts[1] : "unknown";
    }
    
    /**
     * 설명 생성
     */
    private String buildDescription(DetectedPattern pattern, WindowState windowState) {
        return String.format("%s detected with %.1f%% confidence. %s", 
            pattern.getPatternType().name().replace("_", " ").toLowerCase(),
            pattern.getConfidence() * 100,
            pattern.getDescription() != null ? pattern.getDescription() : ""
        );
    }
    
    /**
     * 트리거 메트릭 생성
     */
    private Map<String, Object> buildTriggerMetrics(WindowState windowState, DetectedPattern pattern) {
        Map<String, Object> metrics = new HashMap<>();
        
        // Window State 메트릭
        metrics.put("totalCount", windowState.getTotalCount());
        metrics.put("errorCount", windowState.getErrorCount());
        metrics.put("errorRate", windowState.getErrorRate());
        metrics.put("avgLatency", windowState.getAvgLatency());
        metrics.put("throughput", windowState.getThroughput());
        
        // Pattern 정보
        metrics.put("patternType", pattern.getPatternType().name());
        metrics.put("confidence", pattern.getConfidence());
        metrics.put("currentValue", pattern.getCurrentValue());
        metrics.put("previousValue", pattern.getPreviousValue());
        metrics.put("changeRatio", pattern.getChangeRatio());
        metrics.put("threshold", pattern.getThreshold());
        
        return metrics;
    }
}