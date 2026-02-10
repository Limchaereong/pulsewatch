package com.pulsewatch.core.processor;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.processor.pipeline.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * EventProcessor 통합 테스트
 */
@ExtendWith(MockitoExtension.class)
class EventProcessorTest {
    
    @Mock
    private EventParser eventParser;
    
    @Mock
    private EventGrouper eventGrouper;
    
    @Mock
    private WindowAssigner windowAssigner;
    
    @Mock
    private MetricsAggregator metricsAggregator;
    
    @Mock
    private StateManager stateManager;
    
    @Mock
    private PatternDetectionOrchestrator patternDetector;
    
    @Mock
    private IncidentDecisionMaker incidentDecisionMaker;
    
    @Mock
    private ResultPublisher resultPublisher;
    
    private EventProcessor eventProcessor;
    
    @BeforeEach
    void setUp() {
        eventProcessor = new EventProcessor(
            eventParser,
            eventGrouper,
            windowAssigner,
            metricsAggregator,
            stateManager,
            patternDetector,
            incidentDecisionMaker,
            resultPublisher
        );
    }
    
    @Test
    void testProcessEvent() {
        // Given
        PulseEvent event = createTestEvent();
        
        when(eventParser.parse(any())).thenReturn(event);
        when(eventGrouper.getPartitionKey(any())).thenReturn("test-service:/api/test");
        when(windowAssigner.assignWindows(any())).thenReturn(Collections.emptyList());
        
        // When
        eventProcessor.process(event);
        
        // Then
        verify(eventParser).parse(event);
        verify(eventGrouper).getPartitionKey(event);
        verify(windowAssigner).assignWindows(event);
    }
    
    @Test
    void testProcessEventWithException() {
        // Given
        PulseEvent event = createTestEvent();
        
        when(eventParser.parse(any())).thenThrow(new RuntimeException("Test exception"));
        
        // When & Then
        try {
            eventProcessor.process(event);
        } catch (RuntimeException e) {
            // Expected
        }
        
        verify(eventParser).parse(event);
        verify(eventGrouper, never()).getPartitionKey(any());
    }
    
    private PulseEvent createTestEvent() {
        return PulseEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventTime(Instant.now())
            .serviceId("test-service")
            .apiName("/api/test")
            .eventType(EventType.LOG)
            .statusCode(200)
            .latency(100L)
            .build();
    }
}