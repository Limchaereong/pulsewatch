package com.pulsewatch.alert.service;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.sender.AlertSender;
import com.pulsewatch.alert.sender.AlertChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Alert Service
 * 
 * Incident를 받아서 적절한 채널로 알림 전송
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertService {
    
    private final Map<AlertChannel, AlertSender> alertSenders;
    
    /**
     * Incident 알림 전송
     */
    @Async
    public CompletableFuture<Void> sendAlert(Incident incident) {
        try {
            // Severity별 채널 선택
            List<AlertChannel> channels = selectChannels(incident.getSeverity());
            
            // 각 채널에 비동기로 전송
            List<CompletableFuture<Void>> futures = channels.stream()
                .map(channel -> sendToChannel(channel, incident))
                .toList();
            
            // 모든 전송 완료 대기
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            
            log.info("Alert sent successfully: incidentId={}, severity={}, channels={}", 
                incident.getIncidentId(), incident.getSeverity(), channels);
            
        } catch (Exception e) {
            log.error("Failed to send alert: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Severity별 채널 선택
     */
    private List<AlertChannel> selectChannels(Severity severity) {
        switch (severity) {
            case CRITICAL:
                return Arrays.asList(
                    AlertChannel.SLACK,
                    AlertChannel.EMAIL,
                    AlertChannel.AUTO_ACTION
                );
            case HIGH:
                return Arrays.asList(AlertChannel.SLACK, AlertChannel.EMAIL);
            case MEDIUM:
                return Collections.singletonList(AlertChannel.SLACK);
            case LOW:
                return Collections.singletonList(AlertChannel.WEBHOOK);
            default:
                return Collections.emptyList();
        }
    }
    
    /**
     * 특정 채널로 전송
     */
    @Async
    public CompletableFuture<Void> sendToChannel(AlertChannel channel, Incident incident) {
        AlertSender sender = alertSenders.get(channel);
        
        if (sender == null) {
            log.warn("No sender found for channel: {}", channel);
            return CompletableFuture.completedFuture(null);
        }
        
        try {
            sender.send(incident);
            log.debug("Alert sent to {}: {}", channel, incident.getIncidentId());
        } catch (Exception e) {
            log.error("Failed to send alert to {}: incidentId={}, error={}", 
                channel, incident.getIncidentId(), e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
}