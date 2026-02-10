package com.pulsewatch.core.model;

/**
 * Window 타입 열거형
 */
public enum WindowType {
    
    /**
     * Sliding Window - 슬라이딩 윈도우
     */
    SLIDING("Sliding", "슬라이딩"),
    
    /**
     * Tumbling Window - 텀블링 윈도우
     */
    TUMBLING("Tumbling", "텀블링"),
    
    /**
     * Session Window - 세션 윈도우 (향후 구현)
     */
    SESSION("Session", "세션");
    
    private final String displayName;
    private final String koreanName;
    
    WindowType(String displayName, String koreanName) {
        this.displayName = displayName;
        this.koreanName = koreanName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getKoreanName() {
        return koreanName;
    }
}