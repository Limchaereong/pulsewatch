package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.event.PulseEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 단계 1: Parse & Validate
 * 
 * 이벤트 파싱 및 유효성 검증
 */
@Slf4j
@Component
public class EventParser {
    
    /**
     * 이벤트 파싱 및 검증
     */
    public PulseEvent parse(PulseEvent event) {
        validateRequiredFields(event);
        validateFieldTypes(event);
        normalizeFields(event);
        
        log.debug("Event parsed and validated: eventId={}", event.getEventId());
        return event;
    }
    
    /**
     * 필수 필드 검증
     */
    private void validateRequiredFields(PulseEvent event) {
        if (event.getEventId() == null || event.getEventId().trim().isEmpty()) {
            throw new ValidationException("eventId is required");
        }
        
        if (event.getEventTime() == null) {
            throw new ValidationException("eventTime is required");
        }
        
        if (event.getServiceId() == null || event.getServiceId().trim().isEmpty()) {
            throw new ValidationException("serviceId is required");
        }
        
        if (event.getEventType() == null) {
            throw new ValidationException("eventType is required");
        }
        
        if (event.getApiName() == null || event.getApiName().trim().isEmpty()) {
            throw new ValidationException("apiName is required");
        }
    }
    
    /**
     * 필드 타입 검증
     */
    private void validateFieldTypes(PulseEvent event) {
        // Status Code 검증
        if (event.getStatusCode() != null) {
            if (event.getStatusCode() < 100 || event.getStatusCode() > 599) {
                throw new ValidationException("Invalid statusCode: " + event.getStatusCode());
            }
        }
        
        // Latency 검증
        if (event.getLatency() != null) {
            if (event.getLatency() < 0) {
                throw new ValidationException("Latency cannot be negative: " + event.getLatency());
            }
        }
        
        // EventTime이 미래 시간이 아닌지 검증 (최대 1분 허용)
        long maxFutureMs = 60 * 1000; // 1분
        if (event.getEventTime().toEpochMilli() > System.currentTimeMillis() + maxFutureMs) {
            throw new ValidationException("EventTime is too far in the future");
        }
    }
    
    /**
     * 필드 정규화
     */
    private void normalizeFields(PulseEvent event) {
        // ServiceId 정규화 (소문자, 공백 제거)
        if (event.getServiceId() != null) {
            event.setServiceId(event.getServiceId().trim().toLowerCase());
        }
        
        // ApiName 정규화 (앞뒤 공백 제거)
        if (event.getApiName() != null) {
            event.setApiName(event.getApiName().trim());
        }
        
        // NodeId 정규화
        if (event.getNodeId() != null) {
            event.setNodeId(event.getNodeId().trim());
        }
    }
    
    /**
     * 유효성 검증 예외
     */
    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}