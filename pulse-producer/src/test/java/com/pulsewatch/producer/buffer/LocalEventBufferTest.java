package com.pulsewatch.producer.buffer;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PulseEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LocalEventBufferTest {
    
    private LocalEventBuffer buffer;
    
    @BeforeEach
    void setUp() {
        buffer = new LocalEventBuffer();
    }
    
    @Test
    void offer_shouldAddEventToBuffer() {
        // given
        PulseEvent event = createTestEvent();
        
        // when
        boolean success = buffer.offer(event);
        
        // then
        assertThat(success).isTrue();
        assertThat(buffer.size()).isEqualTo(1);
    }
    
    @Test
    void poll_shouldReturnEventFromBuffer() {
        // given
        PulseEvent event = createTestEvent();
        buffer.offer(event);
        
        // when
        PulseEvent polled = buffer.poll();
        
        // then
        assertThat(polled).isNotNull();
        assertThat(polled.getEventId()).isEqualTo(event.getEventId());
        assertThat(buffer.size()).isEqualTo(0);
    }
    
    @Test
    void drain_shouldReturnMultipleEvents() {
        // given
        for (int i = 0; i < 5; i++) {
            buffer.offer(createTestEvent());
        }
        
        // when
        List<PulseEvent> events = buffer.drain(3);
        
        // then
        assertThat(events).hasSize(3);
        assertThat(buffer.size()).isEqualTo(2);
    }
    
    @Test
    void isEmpty_shouldReturnTrueWhenEmpty() {
        // when & then
        assertThat(buffer.isEmpty()).isTrue();
        
        // given
        buffer.offer(createTestEvent());
        
        // when & then
        assertThat(buffer.isEmpty()).isFalse();
    }
    
    @Test
    void getUsageRatio_shouldCalculateCorrectly() {
        // given
        for (int i = 0; i < 1000; i++) {
            buffer.offer(createTestEvent());
        }
        
        // when
        double usageRatio = buffer.getUsageRatio();
        
        // then
        assertThat(usageRatio).isEqualTo(0.1);  // 1000 / 10000
    }
    
    private PulseEvent createTestEvent() {
        return PulseEvent.builder()
            .eventId("test-" + System.nanoTime())
            .eventTime(Instant.now())
            .serviceId("test-service")
            .nodeId("test-node")
            .eventType(EventType.LOG)
            .apiName("/api/test")
            .statusCode(200)
            .latency(100L)
            .build();
    }
}
