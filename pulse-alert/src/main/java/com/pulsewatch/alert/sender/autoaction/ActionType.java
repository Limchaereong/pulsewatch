package com.pulsewatch.alert.sender.autoaction;

/**
 * 액션 타입 열거형
 */
public enum ActionType {
    
    /**
     * Scale Up - 인스턴스 증가
     */
    SCALE_UP("Scale Up", "인스턴스 수를 증가시킵니다"),
    
    /**
     * Scale Down - 인스턴스 감소
     */
    SCALE_DOWN("Scale Down", "인스턴스 수를 감소시킵니다"),
    
    /**
     * Restart - 서비스 재시작
     */
    RESTART("Restart", "서비스를 재시작합니다"),
    
    /**
     * Circuit Breaker - 회로 차단기 활성화
     */
    CIRCUIT_BREAKER("Circuit Breaker", "회로 차단기를 활성화합니다"),
    
    /**
     * Rate Limit - 요청 제한
     */
    RATE_LIMIT("Rate Limit", "요청 속도를 제한합니다");
    
    private final String displayName;
    private final String description;
    
    ActionType(String displayName, String description) {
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