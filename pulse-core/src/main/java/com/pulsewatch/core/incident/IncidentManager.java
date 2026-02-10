package com.pulsewatch.core.incident;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Incident 중복 관리 및 라이프사이클 관리
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncidentManager {
    
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${incident.deduplication.window-minutes:30}")
    private int deduplicationWindowMinutes;
    
    @Value("${incident.auto-resolve.window-minutes:10}")
    private int autoResolveWindowMinutes;
    
    private static final String INCIDENT_KEY_PREFIX = "incident:active:";
    
    /**
     * Incident 처리 (생성 또는 업데이트)
     * @return 처리된 Incident (새로 생성되었거나 업데이트된 것)
     */
    public Incident processIncident(Incident newIncident) {
        String key = INCIDENT_KEY_PREFIX + newIncident.getKey();
        
        try {
            String existingJson = redisTemplate.opsForValue().get(key);
            
            if (existingJson != null) {
                // 기존 Incident 업데이트
                Incident existing = objectMapper.readValue(existingJson, Incident.class);
                return updateExistingIncident(existing, newIncident, key);
            } else {
                // 새 Incident 생성
                return createNewIncident(newIncident, key);
            }
            
        } catch (Exception e) {
            log.error("Failed to process incident: {}", e.getMessage(), e);
            // 에러 시 새 Incident로 처리
            return createNewIncident(newIncident, key);
        }
    }
    
    /**
     * 새 Incident 생성
     */
    private Incident createNewIncident(Incident incident, String key) {
        try {
            Instant now = Instant.now();
            
            // Incident ID 생성
            if (incident.getIncidentId() == null) {
                incident.setIncidentId(generateIncidentId());
            }
            
            // 초기값 설정
            incident.setStatus(IncidentStatus.OPEN);
            incident.setFirstOccurredAt(now);
            incident.setLastUpdatedAt(now);
            incident.setOccurrenceCount(1);
            
            // Redis에 저장
            String json = objectMapper.writeValueAsString(incident);
            redisTemplate.opsForValue().set(
                key, 
                json, 
                Duration.ofMinutes(deduplicationWindowMinutes)
            );
            
            log.info("Created new incident: id={}, key={}", incident.getIncidentId(), incident.getKey());
            return incident;
            
        } catch (Exception e) {
            log.error("Failed to create new incident: {}", e.getMessage(), e);
            return incident;
        }
    }
    
    /**
     * 기존 Incident 업데이트
     */
    private Incident updateExistingIncident(Incident existing, Incident newData, String key) {
        try {
            Instant now = Instant.now();
            
            // 발생 횟수 증가
            existing.setOccurrenceCount(existing.getOccurrenceCount() + 1);
            existing.setLastUpdatedAt(now);
            
            // 메트릭 업데이트
            existing.setTriggerMetrics(newData.getTriggerMetrics());
            existing.setDescription(newData.getDescription());
            
            // Severity 업그레이드 (더 심각한 것으로)
            if (newData.getSeverity().ordinal() > existing.getSeverity().ordinal()) {
                existing.setSeverity(newData.getSeverity());
            }
            
            // Redis에 저장 (TTL 갱신)
            String json = objectMapper.writeValueAsString(existing);
            redisTemplate.opsForValue().set(
                key, 
                json, 
                Duration.ofMinutes(deduplicationWindowMinutes)
            );
            
            log.debug("Updated existing incident: id={}, count={}", 
                existing.getIncidentId(), existing.getOccurrenceCount());
            
            return existing;
            
        } catch (Exception e) {
            log.error("Failed to update existing incident: {}", e.getMessage(), e);
            return existing;
        }
    }
    
    /**
     * Incident ID 생성
     */
    private String generateIncidentId() {
        return "INC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Incident가 새로 생성된 것인지 확인
     */
    public boolean isNewIncident(Incident incident) {
        return incident.getOccurrenceCount() == 1;
    }
    
    /**
     * Incident 해결 처리
     */
    public void resolveIncident(String serviceId, String apiName, String patternType) {
        String key = INCIDENT_KEY_PREFIX + 
            Incident.generateKey(serviceId, apiName, 
                com.pulsewatch.common.model.PatternType.valueOf(patternType));
        
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                Incident incident = objectMapper.readValue(json, Incident.class);
                incident.setStatus(IncidentStatus.RESOLVED);
                incident.setResolvedAt(Instant.now());
                
                // Redis에서 제거 (더 이상 active하지 않음)
                redisTemplate.delete(key);
                
                log.info("Resolved incident: id={}", incident.getIncidentId());
            }
        } catch (Exception e) {
            log.error("Failed to resolve incident: {}", e.getMessage(), e);
        }
    }
}
