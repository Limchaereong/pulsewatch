package com.pulsewatch.alert.service;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.sender.AlertChannel;
import com.pulsewatch.alert.sender.AlertSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AlertService 테스트
 */
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {
    
    @Mock
    private Map<AlertChannel, AlertSender> alertSenders;
    
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    
    @Mock
    private ValueOperations<String, Object> valueOperations;
    
    @Mock
    private AlertSender slackSender;
    
    @Mock
    private AlertSender emailSender;
    
    private AlertService alertService;
    
    @BeforeEach
    void setUp() {
        alertService = new AlertService(alertSenders);
    }
    
    @Test
    void testSendAlert_Critical_ShouldSendToMultipleChannels() {
        // Given
        Incident incident = createTestIncident(Severity.CRITICAL);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(alertSenders.get(AlertChannel.SLACK)).thenReturn(slackSender);
        when(alertSenders.get(AlertChannel.EMAIL)).thenReturn(emailSender);
        
        // When
        alertService.sendAlert(incident);
        
        // Then
        verify(slackSender, timeout(1000)).send(incident);
        verify(emailSender, timeout(1000)).send(incident);
    }
    
    @Test
    void testSendAlert_High_ShouldSendToSlackAndEmail() {
        // Given
        Incident incident = createTestIncident(Severity.HIGH);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(alertSenders.get(AlertChannel.SLACK)).thenReturn(slackSender);
        when(alertSenders.get(AlertChannel.EMAIL)).thenReturn(emailSender);
        
        // When
        alertService.sendAlert(incident);
        
        // Then
        verify(slackSender, timeout(1000)).send(incident);
        verify(emailSender, timeout(1000)).send(incident);
    }
    
    @Test
    void testSendAlert_Medium_ShouldSendToSlackOnly() {
        // Given
        Incident incident = createTestIncident(Severity.MEDIUM);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(alertSenders.get(AlertChannel.SLACK)).thenReturn(slackSender);
        
        // When
        alertService.sendAlert(incident);
        
        // Then
        verify(slackSender, timeout(1000)).send(incident);
        verify(emailSender, never()).send(any());
    }
    
    @Test
    void testSendAlert_Duplicate_ShouldBeIgnored() {
        // Given
        Incident incident = createTestIncident(Severity.CRITICAL);
        when(valueOperations.get(anyString())).thenReturn("5"); // 이미 5번 전송됨
        
        // When
        alertService.sendAlert(incident);
        
        // Then
        verify(slackSender, never()).send(any());
        verify(emailSender, never()).send(any());
    }
    
    private Incident createTestIncident(Severity severity) {
        return Incident.builder()
            .incidentId("test-incident-001")
            .serviceId("user-service")
            .apiName("/api/users")
            .patternType(PatternType.ERROR_SPIKE)
            .severity(severity)
            .status(IncidentStatus.OPEN)
            .detectedAt(Instant.now())
            .description("Test incident for alert service")
            .triggerMetrics(new HashMap<>())
            .build();
    }
}