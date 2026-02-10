package com.pulsewatch.producer.normalizer;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PulseEvent;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event Normalization Layer
 * 
 * HTTP 요청/응답 정보를 PulseEvent로 변환
 */
@Slf4j
@Component
public class EventNormalizer {
    
    @Value("${pulse.service-id}")
    private String serviceId;
    
    @Value("${pulse.node-id:${HOSTNAME:localhost}}")
    private String nodeId;
    
    /**
     * HTTP 요청/응답을 PulseEvent로 변환
     * 
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param latency 응답 시간 (밀리초)
     * @return PulseEvent
     */
    public PulseEvent normalize(HttpServletRequest request,
                               HttpServletResponse response,
                               long latency) {
        
        String apiName = normalizeApiName(request.getRequestURI());
        int statusCode = response.getStatus();
        EventType eventType = determineEventType(statusCode);
        
        PulseEvent.PulseEventBuilder builder = PulseEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventTime(Instant.now())
            .serviceId(serviceId)
            .nodeId(nodeId)
            .eventType(eventType)
            .apiName(apiName)
            .statusCode(statusCode)
            .latency(latency);
        
        // 에러 이벤트인 경우 추가 정보
        if (eventType == EventType.ERROR) {
            builder.errorCode(String.valueOf(statusCode))
                   .message(extractErrorMessage(request, response));
        }
        
        // 추가 필드
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("method", request.getMethod());
        additionalFields.put("userAgent", request.getHeader("User-Agent"));
        additionalFields.put("remoteAddr", request.getRemoteAddr());
        builder.additionalFields(additionalFields);
        
        return builder.build();
    }
    
    /**
     * API 이름 정규화
     * 
     * 동적 경로 파라미터를 플레이스홀더로 변환
     * 예: /api/users/123 -> /api/users/{id}
     *     /api/orders/abc-def-123 -> /api/orders/{uuid}
     * 
     * @param uri 원본 URI
     * @return 정규화된 API 이름
     */
    private String normalizeApiName(String uri) {
        if (uri == null) {
            return "/unknown";
        }
        
        // 쿼리 파라미터 제거
        int queryIndex = uri.indexOf('?');
        if (queryIndex > 0) {
            uri = uri.substring(0, queryIndex);
        }
        
        // 숫자로만 구성된 경로 파라미터 -> {id}
        String normalized = uri.replaceAll("/\\d+", "/{id}");
        
        // UUID 형식 경로 파라미터 (하이픈 포함 영숫자) -> {uuid}
        normalized = normalized.replaceAll("/[a-zA-Z0-9]+-[a-zA-Z0-9-]+", "/{uuid}");
        
        // 긴 영숫자 문자열 -> {param}
        normalized = normalized.replaceAll("/[a-zA-Z0-9]{20,}", "/{param}");
        
        return normalized;
    }
    
    /**
     * 상태 코드로 이벤트 타입 결정
     * 
     * @param statusCode HTTP 상태 코드
     * @return EventType
     */
    private EventType determineEventType(int statusCode) {
        if (statusCode >= 400) {
            return EventType.ERROR;
        } else {
            return EventType.LOG;
        }
    }
    
    /**
     * 에러 메시지 추출
     * 
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @return 에러 메시지
     */
    private String extractErrorMessage(HttpServletRequest request, 
                                      HttpServletResponse response) {
        Object errorMessage = request.getAttribute("javax.servlet.error.message");
        if (errorMessage != null) {
            return errorMessage.toString();
        }
        
        return String.format("HTTP %d error on %s %s",
            response.getStatus(),
            request.getMethod(),
            request.getRequestURI());
    }
}
