package com.pulsewatch.alert.sender.slack;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.alert.sender.AlertChannel;
import com.pulsewatch.alert.sender.AlertSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Slack 알림 전송자
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "alert.slack.enabled", havingValue = "true")
public class SlackSender implements AlertSender {
    
    private final WebClient webClient;
    
    @Value("${alert.slack.webhook-url}")
    private String webhookUrl;
    
    @Override
    public void send(Incident incident) {
        try {
            SlackMessage message = buildSlackMessage(incident);
            
            webClient.post()
                .uri(webhookUrl)
                .bodyValue(message)
                .retrieve()
                .bodyToMono(String.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1)))
                .timeout(Duration.ofSeconds(10))
                .doOnSuccess(response -> 
                    log.info("Slack alert sent successfully: {}", incident.getIncidentId()))
                .doOnError(error -> 
                    log.error("Failed to send Slack alert: {}", incident.getIncidentId(), error))
                .subscribe();
                
        } catch (Exception e) {
            log.error("Failed to send Slack alert: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
    }
    
    @Override
    public AlertChannel getChannel() {
        return AlertChannel.SLACK;
    }
    
    @Override
    public boolean isEnabled() {
        return webhookUrl != null && !webhookUrl.trim().isEmpty();
    }
    
    /**
     * Slack 메시지 생성
     */
    private SlackMessage buildSlackMessage(Incident incident) {
        String color = getSeverityColor(incident.getSeverity());
        String title = String.format("%s %s Detected",
            incident.getSeverity().getEmoji(),
            incident.getPatternType().getDisplayName()
        );
        
        SlackAttachment attachment = SlackAttachment.builder()
            .color(color)
            .title(title)
            .text(incident.getDescription())
            .fields(buildFields(incident))
            .footer("PulseWatch Incident Detection")
            .ts(incident.getDetectedAt().getEpochSecond())
            .build();
        
        return SlackMessage.builder()
            .text(String.format("🚨 *%s* incident detected in *%s*", 
                incident.getSeverity().getDisplayName(), 
                incident.getServiceId()))
            .attachments(Arrays.asList(attachment))
            .build();
    }
    
    /**
     * Severity별 색상 반환
     */
    private String getSeverityColor(com.pulsewatch.common.model.Severity severity) {
        switch (severity) {
            case CRITICAL: return "danger";   // 빨간색
            case HIGH: return "warning";      // 주황색
            case MEDIUM: return "good";       // 초록색
            case LOW: return "#439FE0";       // 파란색
            default: return "good";
        }
    }
    
    /**
     * Slack 필드 생성
     */
    private List<SlackField> buildFields(Incident incident) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        return Arrays.asList(
            SlackField.builder()
                .title("Service")
                .value(incident.getServiceId())
                .shortField(true)
                .build(),
            SlackField.builder()
                .title("API")
                .value(incident.getApiName())
                .shortField(true)
                .build(),
            SlackField.builder()
                .title("Pattern")
                .value(incident.getPatternType().getDisplayName())
                .shortField(true)
                .build(),
            SlackField.builder()
                .title("Severity")
                .value(String.format("%s %s", 
                    incident.getSeverity().getEmoji(), 
                    incident.getSeverity().getDisplayName()))
                .shortField(true)
                .build(),
            SlackField.builder()
                .title("Detected At")
                .value(incident.getDetectedAt().atZone(java.time.ZoneId.systemDefault())
                    .format(formatter))
                .shortField(true)
                .build(),
            SlackField.builder()
                .title("Incident ID")
                .value(incident.getIncidentId())
                .shortField(true)
                .build()
        );
    }
}