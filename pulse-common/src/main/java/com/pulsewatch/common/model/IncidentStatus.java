package com.pulsewatch.common.model;

/**
 * Incident 상태 열거형
 */
public enum IncidentStatus {
    
    /**
     * 열림 - 새로 생성된 상태
     */
    OPEN("Open", "열림"),
    
    /**
     * 진행 중 - 대응 중인 상태
     */
    IN_PROGRESS("In Progress", "진행 중"),
    
    /**
     * 해결됨 - 해결된 상태
     */
    RESOLVED("Resolved", "해결됨"),
    
    /**
     * 닫힘 - 완전히 종료된 상태
     */
    CLOSED("Closed", "닫힘"),
    
    /**
     * 재발 - 다시 발생한 상태
     */
    REOPENED("Reopened", "재발");
    
    private final String displayName;
    private final String koreanName;
    
    IncidentStatus(String displayName, String koreanName) {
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
