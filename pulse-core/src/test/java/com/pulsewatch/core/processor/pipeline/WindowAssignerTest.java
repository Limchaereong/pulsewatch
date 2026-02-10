package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.model.WindowType;
import com.pulsewatch.core.model.WindowedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WindowAssigner 테스트
 */
class WindowAssignerTest {
    
    private WindowAssigner windowAssigner;
    
    @BeforeEach
    void setUp() {
        windowAssigner = new WindowAssigner();
    }
    
    @Test
    void testAssignWindows() {
        // Given
        PulseEvent event = createTestEvent();
        
        // When
        List<WindowedEvent> windowedEvents = windowAssigner.assignWindows(event);
        
        // Then
        assertFalse(windowedEvents.isEmpty());
        
        // 1분 Sliding Window들 확인
        long slidingWindows1m = windowedEvents.stream()
            .filter(we -> we.getWindow().getType() == WindowType.SLIDING)
            .filter(we -> we.getWindow().getSize().toMinutes() == 1)
            .count();
        assertTrue(slidingWindows1m > 0);
        
        // 5분 Sliding Window들 확인
        long slidingWindows5m = windowedEvents.stream()
            .filter(we -> we.getWindow().getType() == WindowType.SLIDING)
            .filter(we -> we.getWindow().getSize().toMinutes() == 5)
            .count();
        assertTrue(slidingWindows5m > 0);
        
        // 1시간 Tumbling Window 확인
        long tumblingWindows1h = windowedEvents.stream()
            .filter(we -> we.getWindow().getType() == WindowType.TUMBLING)
            .filter(we -> we.getWindow().getSize().toHours() == 1)
            .count();
        assertEquals(1, tumblingWindows1h);
    }
    
    @Test
    void testWindowContainsEvent() {
        // Given
        PulseEvent event = createTestEvent();
        
        // When
        List<WindowedEvent> windowedEvents = windowAssigner.assignWindows(event);
        
        // Then
        for (WindowedEvent windowedEvent : windowedEvents) {
            assertTrue(windowedEvent.getWindow().contains(event.getEventTime()),
                "Window should contain the event time");
        }
    }
    
    @Test
    void testTumblingWindowAlignment() {
        // Given
        Instant eventTime = Instant.parse("2026-02-06T06:30:00Z");
        PulseEvent event = createTestEvent(eventTime);
        
        // When
        List<WindowedEvent> windowedEvents = windowAssigner.assignWindows(event);
        
        // Then
        WindowedEvent tumblingWindow = windowedEvents.stream()
            .filter(we -> we.getWindow().getType() == WindowType.TUMBLING)
            .findFirst()
            .orElseThrow();
        
        // 1시간 Tumbling Window는 정시에 시작해야 함
        assertEquals(0, tumblingWindow.getWindow().getStart().getEpochSecond() % 3600);
    }
    
    private PulseEvent createTestEvent() {
        return createTestEvent(Instant.now());
    }
    
    private PulseEvent createTestEvent(Instant eventTime) {
        return PulseEvent.builder()
            .eventId(UUID.randomUUID().toString())
            .eventTime(eventTime)
            .serviceId("test-service")
            .apiName("/api/test")
            .eventType(EventType.LOG)
            .statusCode(200)
            .latency(100L)
            .build();
    }
}