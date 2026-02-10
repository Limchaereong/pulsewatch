package com.pulsewatch.alert.sender;

/**
 * Alert Channel 열거형
 */
public enum AlertChannel {
    
    /**
     * Slack 알림
     */
    SLACK("Slack", "슬랙 알림"),
    
    /**
     * Email 알림
     */
    EMAIL("Email", "이메일 알림"),
    
    /**
     * Webhook 알림
     */
    WEBHOOK("Webhook", "웹훅 알림"),
    
    /**
     * 자동 액션 (Kubernetes Scaling 등)
     */
    AUTO_ACTION("Auto Action", "자동 액션"),
    
    /**
     * SMS 알림 (향후 구현)
     */
    SMS("SMS", "SMS 알림");
    
    private final String displayName;
    private final String description;
    
    AlertChannel(String displayName, String description) {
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