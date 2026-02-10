package com.pulsewatch.alert.sender;

import com.pulsewatch.common.model.Incident;

/**
 * Alert Sender 인터페이스
 */
public interface AlertSender {
    
    /**
     * Incident 알림 전송
     * 
     * @param incident 전송할 Incident
     */
    void send(Incident incident);
    
    /**
     * 지원하는 채널 반환
     * 
     * @return 지원하는 AlertChannel
     */
    AlertChannel getChannel();
    
    /**
     * 활성화 여부 확인
     * 
     * @return 활성화 여부
     */
    boolean isEnabled();
}