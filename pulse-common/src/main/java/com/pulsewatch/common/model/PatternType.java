package com.pulsewatch.common.model;

/**
 * 패턴 타입 열거형
 */
public enum PatternType {
    
    /**
     * 에러율 급증
     */
    ERROR_SPIKE("Error Spike", "에러율이 급격히 증가했습니다"),
    
    /**
     * 레이턴시 성능 저하
     */
    LATENCY_DEGRADATION("Latency Degradation", "응답 시간이 급격히 증가했습니다"),
    
    /**
     * 처리량 급감
     */
    THROUGHPUT_DROP("Throughput Drop", "처리량이 급격히 감소했습니다"),
    
    /**
     * 연쇄 장애
     */
    CASCADING_FAILURE("Cascading Failure", "연쇄 장애가 감지되었습니다");
    
    private final String displayName;
    private final String description;
    
    PatternType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}
