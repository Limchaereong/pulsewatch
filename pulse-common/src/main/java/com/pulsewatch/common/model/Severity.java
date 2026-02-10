package com.pulsewatch.common.model;

/**
 * 심각도 열거형
 */
public enum Severity {
    
    /**
     * 낮음 - 모니터링 필요
     */
    LOW(1, "Low", "낮음"),
    
    /**
     * 보통 - 주의 필요
     */
    MEDIUM(2, "Medium", "보통"),
    
    /**
     * 높음 - 즉시 대응 필요
     */
    HIGH(3, "High", "높음"),
    
    /**
     * 심각 - 긴급 대응 필요
     */
    CRITICAL(4, "Critical", "심각");
    
    private final int level;
    private final String displayName;
    private final String koreanName;
    
    Severity(int level, String displayName, String koreanName) {
        this.level = level;
        this.displayName = displayName;
        this.koreanName = koreanName;
    }
    
    public int getLevel() {
        return level;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getKoreanName() {
        return koreanName;
    }
    
    /**
     * Severity별 이모지 반환
     */
    public String getEmoji() {
        switch (this) {
            case CRITICAL: return "🔴";
            case HIGH: return "🟠";
            case MEDIUM: return "🟡";
            case LOW: return "🟢";
            default: return "⚪";
        }
    }
    
    /**
     * 더 심각한 레벨인지 확인
     */
    public boolean isMoreSevereThan(Severity other) {
        return this.level > other.level;
    }
}
