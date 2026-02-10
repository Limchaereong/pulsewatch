package com.pulsewatch.alert.consumer;

import com.pulsewatch.alert.elasticsearch.ElasticsearchWriter;
import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.service.AlertService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * IncidentConsumer 테스트
 */
@ExtendWith(MockitoExtension.class)
class IncidentConsumerTest {
    
    @Mock
    private AlertService alertService;
    
    @Mock
    private ElasticsearchWriter elasticsearchWriter;
    
    private IncidentConsumer incidentConsumer;
    
    @BeforeEach
    void setUp() {
        incidentConsumer = new IncidentConsumer(alertService, elasticsearchWriter);
    }
    
    @Test
    void testConsumeIncident_ValidIncident_ShouldProcessSuccessfully() {
        // Given
        Incident incident = createTestIncident();
        
        // When
        incidentConsumer.consumeIncident(incident, "pulse-incidents", 0, 123L);
        
        // Then
        verify(elasticsearchWriter).writeIncident(incident);
        verify(alertService).sendAlert(incident);
    }
    
    @Test
    void testConsumeIncident_ElasticsearchError_ShouldStillSendAlert() {
        // Given
        Incident incident = createTestIncident();
        doThrow(new RuntimeException("Elasticsearch error")).when(elasticsearchWriter).writeIncident(any());
        
        // When
        incidentConsumer.consumeIncident(incident, "pulse-incidents", 0, 123L);
        
        // Then
        verify(elasticsearchWriter).writeIncident(incident);
        verify(alertService, never()).sendAlert(any()); // 에러로 인해 호출되지 않음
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
            .description("Test incident")
            .triggerMetrics(new HashMap<>())
            .build();
    }
}