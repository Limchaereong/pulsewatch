package com.pulsewatch.common.event;

/**
 * 이벤트 유형
 */
public enum EventType {
    /**
     * 로그 이벤트 (HTTP 요청/응답)
     */
    LOG,
    
    /**
     * 메트릭 이벤트 (시스템 메트릭)
     */
    METRIC,
    
    /**
     * 인증 이벤트 (로그인, 로그아웃)
     */
    AUTH,
    
    /**
     * 에러 이벤트 (예외, 장애)
     */
    ERROR
}
