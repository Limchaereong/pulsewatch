package com.pulsewatch.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Incident 모델 (공통)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Incident {
    
    private String incidentId;
    private String serviceId;
    private String apiName;
    private PatternType patternType;
    private Severity severity;
    private IncidentStatus status;
    private Instant detectedAt;
    private Instant resolvedAt;
    private Instant lastUpdatedAt;  // 마지막 업데이트 시간
    private String description;
    private Map<String, Object> triggerMetrics;
    
    // 중복 발생 추적
    private Integer occurrenceCount;  // 발생 횟수
    private Instant firstOccurredAt;  // 최초 발생 시간
    
    // 추가 정보
    private String assignedTo;
    private String resolution;
    private Integer escalationLevel;
    
    /**
     * Incident 키 생성 (중복 체크용)
     */
    public static String generateKey(String serviceId, String apiName, PatternType patternType) {
        return String.format("%s:%s:%s", serviceId, apiName, patternType.name());
    }
    
    /**
     * 이 Incident의 키 반환
     */
    public String getKey() {
        return generateKey(serviceId, apiName, patternType);
    }
}
