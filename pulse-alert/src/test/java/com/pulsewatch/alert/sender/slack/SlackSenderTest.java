package com.pulsewatch.alert.sender.slack;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.sender.AlertChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SlackSender 테스트
 */
@ExtendWith(MockitoExtension.class)
class SlackSenderTest {
    
    @Mock
    private WebClient webClient;
    
    private SlackSender slackSender;
    
    @BeforeEach
    void setUp() {
        slackSender = new SlackSender(webClient);
        ReflectionTestUtils.setField(slackSender, "webhookUrl", "https://hooks.slack.com/test");
    }
    
    @Test
    void testGetChannel_ShouldReturnSlack() {
        // When
        AlertChannel channel = slackSender.getChannel();
        
        // Then
        assertEquals(AlertChannel.SLACK, channel);
    }
    
    @Test
    void testIsEnabled_WithWebhookUrl_ShouldReturnTrue() {
        // When
        boolean enabled = slackSender.isEnabled();
        
        // Then
        assertTrue(enabled);
    }
    
    @Test
    void testIsEnabled_WithoutWebhookUrl_ShouldReturnFalse() {
        // Given
        ReflectionTestUtils.setField(slackSender, "webhookUrl", null);
        
        // When
        boolean enabled = slackSender.isEnabled();
        
        // Then
        assertFalse(enabled);
    }
    
    @Test
    void testIsEnabled_WithEmptyWebhookUrl_ShouldReturnFalse() {
        // Given
        ReflectionTestUtils.setField(slackSender, "webhookUrl", "");
        
        // When
        boolean enabled = slackSender.isEnabled();
        
        // Then
        assertFalse(enabled);
    }
    
    @Test
    void testSend_ShouldNotThrowException() {
        // Given
        Incident incident = createTestIncident();
        
        // When & Then
        assertDoesNotThrow(() -> slackSender.send(incident));
    }
    
    private Incident createTestIncident() {
        return Incident.builder()
            .incidentId("test-incident-001")
            .serviceId("user-service")
            .apiName("/api/users")
            .patternType(PatternType.ERROR_SPIKE)
            .severity(Severity.CRITICAL)
            .status(IncidentStatus.OPEN)
            .detectedAt(Instant.now())
            .description("Test incident for Slack notification")
            .triggerMetrics(new HashMap<>())
            .build();
    }
}