package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.core.model.BaselineState;
import com.pulsewatch.core.model.Window;
import com.pulsewatch.core.model.WindowState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

/**
 * 단계 5: State Management
 * 
 * Window State를 Redis에 저장/조회
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StateManager {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * Window State 저장
     */
    public void saveWindowState(String partitionKey, WindowState state) {
        String key = generateWindowKey(partitionKey, state.getWindow());
        
        try {
            // TTL 설정 (Window 타입에 따라 다름)
            Duration ttl = getTTL(state.getWindow());
            
            redisTemplate.opsForValue().set(key, state, ttl);
            
            log.debug("Saved window state: key={}, totalCount={}, errorRate={}", 
                key, state.getTotalCount(), state.getErrorRate());
                
        } catch (Exception e) {
            log.error("Failed to save window state: key={}, error={}", key, e.getMessage(), e);
        }
    }
    
    /**
     * 이전 Window State 조회
     */
    public WindowState getPreviousWindowState(String partitionKey, Window window) {
        Window previousWindow = window.previous();
        String key = generateWindowKey(partitionKey, previousWindow);
        
        try {
            Object result = redisTemplate.opsForValue().get(key);
            if (result instanceof WindowState) {
                log.debug("Retrieved previous window state: key={}", key);
                return (WindowState) result;
            }
        } catch (Exception e) {
            log.error("Failed to get previous window state: key={}, error={}", key, e.getMessage(), e);
        }
        
        return null;
    }
    
    /**
     * Window Key 생성
     */
    private String generateWindowKey(String partitionKey, Window window) {
        return String.format("window:%s:%s:%d:%d",
            partitionKey,
            window.getType().name().toLowerCase(),
            window.getStart().toEpochMilli(),
            window.getEnd().toEpochMilli()
        );
    }
    
    /**
     * TTL 계산
     */
    private Duration getTTL(Window window) {
        switch (window.getType()) {
            case SLIDING:
                // Sliding Window는 Window 크기의 2배
                return window.getSize().multipliedBy(2);
            case TUMBLING:
                // Tumbling Window는 Window 크기의 3배
                return window.getSize().multipliedBy(3);
            default:
                return Duration.ofHours(1);
        }
    }
    
    /**
     * 모든 파티션 키 조회 (Baseline 계산용)
     */
    public Set<String> getAllPartitionKeys() {
        try {
            Set<String> keys = redisTemplate.keys("window:*");
            return keys.stream()
                .map(key -> key.split(":")[1]) // window:partitionKey:type:start:end
                .collect(java.util.stream.Collectors.toSet());
        } catch (Exception e) {
            log.error("Failed to get all partition keys: error={}", e.getMessage(), e);
            return Set.of();
        }
    }
    
    /**
     * Baseline 저장
     */
    public void saveBaseline(String partitionKey, BaselineState baseline) {
        String key = "baseline:" + partitionKey;
        
        try {
            redisTemplate.opsForValue().set(key, baseline, Duration.ofDays(7));
            log.debug("Saved baseline: partitionKey={}, confidence={}", partitionKey, baseline.getConfidence());
        } catch (Exception e) {
            log.error("Failed to save baseline: partitionKey={}, error={}", partitionKey, e.getMessage(), e);
        }
    }
    
    /**
     * Baseline 조회
     */
    public BaselineState getBaseline(String partitionKey) {
        String key = "baseline:" + partitionKey;
        
        try {
            Object result = redisTemplate.opsForValue().get(key);
            if (result instanceof BaselineState) {
                log.debug("Retrieved baseline: partitionKey={}", partitionKey);
                return (BaselineState) result;
            }
        } catch (Exception e) {
            log.error("Failed to get baseline: partitionKey={}, error={}", partitionKey, e.getMessage(), e);
        }
        
        return null;
    }
}