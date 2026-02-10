package com.pulsewatch.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * PulseWatch 표준 이벤트 데이터 구조
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PulseEvent {
    
    /**
     * 이벤트 고유 ID
     */
    private String eventId;
    
    /**
     * 이벤트 발생 시각 (Event Time)
     */
    private Instant eventTime;
    
    /**
     * 서비스 식별자
     */
    private String serviceId;
    
    /**
     * 노드/인스턴스 식별자
     */
    private String nodeId;
    
    /**
     * 이벤트 유형
     */
    private EventType eventType;
    
    /**
     * API 엔드포인트 (LOG, ERROR 이벤트)
     */
    private String apiName;
    
    /**
     * HTTP 상태 코드 (LOG, ERROR 이벤트)
     */
    private Integer statusCode;
    
    /**
     * 응답 시간 (밀리초)
     */
    private Long latency;
    
    /**
     * 에러 코드 (ERROR 이벤트)
     */
    private String errorCode;
    
    /**
     * 사용자 식별자 (AUTH 이벤트)
     */
    private String userId;
    
    /**
     * 클라이언트 식별자 (AUTH 이벤트)
     */
    private String clientId;
    
    /**
     * 이벤트 메시지
     */
    private String message;
    
    /**
     * 확장 필드
     */
    private Map<String, Object> additionalFields;
    
    /**
     * 에러 이벤트인지 확인
     */
    public boolean isError() {
        return eventType == EventType.ERROR || 
               (statusCode != null && statusCode >= 400);
    }
    
    /**
     * 성공 이벤트인지 확인
     */
    public boolean isSuccess() {
        return statusCode != null && statusCode >= 200 && statusCode < 300;
    }
}
