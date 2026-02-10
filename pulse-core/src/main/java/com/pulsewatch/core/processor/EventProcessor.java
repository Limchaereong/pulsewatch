package com.pulsewatch.core.processor;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.model.DetectedPattern;
import com.pulsewatch.common.model.Incident;
import com.pulsewatch.core.model.WindowState;
import com.pulsewatch.core.model.WindowedEvent;
import com.pulsewatch.core.processor.pipeline.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Event Processor
 * 
 * 8단계 처리 파이프라인을 순차적으로 실행
 * 1. Parse & Validate
 * 2. Partition Key Grouping
 * 3. Window Assign
 * 4. Aggregate Metrics
 * 5. State Management
 * 6. Pattern Detection
 * 7. Incident Decision
 * 8. Publish Results
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventProcessor {
    
    private final EventParser eventParser;
    private final EventGrouper eventGrouper;
    private final WindowAssigner windowAssigner;
    private final MetricsAggregator metricsAggregator;
    private final StateManager stateManager;
    private final PatternDetectionOrchestrator patternDetector;
    private final IncidentDecisionMaker incidentDecisionMaker;
    private final ResultPublisher resultPublisher;
    
    /**
     * 이벤트 처리 메인 메서드
     */
    public void process(PulseEvent event) {
        try {
            // 1. Parse & Validate
            PulseEvent validatedEvent = eventParser.parse(event);
            
            // 2. Partition Key Grouping
            String partitionKey = eventGrouper.getPartitionKey(validatedEvent);
            
            // 3. Window Assign
            List<WindowedEvent> windowedEvents = windowAssigner.assignWindows(validatedEvent);
            
            // 각 Window에 대해 처리
            for (WindowedEvent windowedEvent : windowedEvents) {
                processWindowedEvent(partitionKey, windowedEvent);
            }
            
        } catch (Exception e) {
            log.error("Failed to process event: eventId={}, error={}", 
                event.getEventId(), e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * Window별 이벤트 처리
     */
    private void processWindowedEvent(String partitionKey, WindowedEvent windowedEvent) {
        try {
            // partitionKey 설정
            windowedEvent.setPartitionKey(partitionKey);
            
            // 4. Aggregate Metrics
            WindowState windowState = metricsAggregator.aggregate(windowedEvent);
            
            // 5. State Management
            stateManager.saveWindowState(partitionKey, windowState);
            
            // 6. Pattern Detection
            List<DetectedPattern> patterns = patternDetector.detectAll(partitionKey, windowState);
            
            // 7. Incident Decision
            for (DetectedPattern pattern : patterns) {
                Incident incident = incidentDecisionMaker.createIncident(partitionKey, windowState, pattern);
                if (incident != null) {
                    // 8. Publish Results
                    resultPublisher.publishIncident(incident);
                }
            }
            
            // Window State 결과 발행
            resultPublisher.publishWindowState(partitionKey, windowState);
            
        } catch (Exception e) {
            log.error("Failed to process windowed event: partitionKey={}, window={}, error={}", 
                partitionKey, windowedEvent.getWindow(), e.getMessage(), e);
        }
    }
}