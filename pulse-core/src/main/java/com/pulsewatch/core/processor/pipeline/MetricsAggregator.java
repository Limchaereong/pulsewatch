package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.model.WindowState;
import com.pulsewatch.core.model.WindowedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 단계 4: Aggregate Metrics
 * 
 * Window 내 이벤트들의 메트릭 집계
 */
@Slf4j
@Component
public class MetricsAggregator {
    
    // Window별 상태 저장 (메모리 기반)
    private final ConcurrentMap<String, WindowState> windowStates = new ConcurrentHashMap<>();
    
    /**
     * Window 이벤트 집계
     */
    public WindowState aggregate(WindowedEvent windowedEvent) {
        String windowKey = generateWindowKey(windowedEvent);
        PulseEvent event = windowedEvent.getEvent();
        
        // Window State 가져오기 또는 생성
        WindowState state = windowStates.computeIfAbsent(
            windowKey,
            k -> {
                WindowState newState = new WindowState(windowedEvent.getWindow());
                newState.setPartitionKey(windowedEvent.getPartitionKey());
                return newState;
            }
        );
        
        // 동기화된 메트릭 업데이트
        synchronized (state) {
            updateMetrics(state, event);
        }
        
        log.debug("Aggregated metrics: windowKey={}, totalCount={}, errorCount={}, avgLatency={}", 
            windowKey, state.getTotalCount(), state.getErrorCount(), state.getAvgLatency());
        
        return state;
    }
    
    /**
     * Window 키 생성
     */
    private String generateWindowKey(WindowedEvent windowedEvent) {
        return String.format("%s:%s",
            windowedEvent.getPartitionKey(),
            windowedEvent.getWindow().getId()
        );
    }
    
    /**
     * 메트릭 업데이트
     */
    private void updateMetrics(WindowState state, PulseEvent event) {
        // 총 요청 수 증가
        state.incrementTotalCount();
        
        // 에러/성공 카운트 업데이트
        if (isErrorEvent(event)) {
            state.incrementErrorCount();
        } else {
            state.incrementSuccessCount();
        }
        
        // 레이턴시 추가
        if (event.getLatency() != null && event.getLatency() > 0) {
            state.addLatency(event.getLatency());
        }
        
        // 계산된 메트릭 업데이트
        state.updateCalculatedMetrics();
    }
    
    /**
     * 에러 이벤트 판단
     */
    private boolean isErrorEvent(PulseEvent event) {
        // Status Code 기반 판단
        if (event.getStatusCode() != null) {
            return event.getStatusCode() >= 400;
        }
        
        // Error Code 기반 판단
        if (event.getErrorCode() != null && !event.getErrorCode().trim().isEmpty()) {
            return true;
        }
        
        // PulseEvent의 error 필드 확인
        if (event.getAdditionalFields() != null) {
            Object errorField = event.getAdditionalFields().get("error");
            if (errorField instanceof Boolean) {
                return (Boolean) errorField;
            }
        }
        
        return false;
    }
    
    /**
     * Window State 조회
     */
    public WindowState getWindowState(String windowKey) {
        return windowStates.get(windowKey);
    }
    
    /**
     * 만료된 Window State 정리
     */
    public void cleanupExpiredWindows() {
        long currentTime = System.currentTimeMillis();
        long expirationTime = 24 * 60 * 60 * 1000; // 24시간
        
        windowStates.entrySet().removeIf(entry -> {
            WindowState state = entry.getValue();
            long windowEndTime = state.getWindow().getEnd().toEpochMilli();
            return (currentTime - windowEndTime) > expirationTime;
        });
        
        log.debug("Cleaned up expired windows. Current window count: {}", windowStates.size());
    }
}