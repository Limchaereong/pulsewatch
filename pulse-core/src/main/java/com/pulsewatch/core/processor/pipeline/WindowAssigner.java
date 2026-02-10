package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.model.Window;
import com.pulsewatch.core.model.WindowType;
import com.pulsewatch.core.model.WindowedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 단계 3: Window Assign
 * 
 * 이벤트를 시간 기반 Window에 할당
 */
@Slf4j
@Component
public class WindowAssigner {
    
    /**
     * 이벤트를 여러 Window에 할당
     */
    public List<WindowedEvent> assignWindows(PulseEvent event) {
        List<WindowedEvent> windowedEvents = new ArrayList<>();
        Instant eventTime = event.getEventTime();
        
        // 1분 Sliding Window (10초마다 슬라이드)
        windowedEvents.addAll(
            assignSlidingWindows(event, Duration.ofMinutes(1), Duration.ofSeconds(10))
        );
        
        // 5분 Sliding Window (1분마다 슬라이드)
        windowedEvents.addAll(
            assignSlidingWindows(event, Duration.ofMinutes(5), Duration.ofMinutes(1))
        );
        
        // 1시간 Tumbling Window
        windowedEvents.add(
            assignTumblingWindow(event, Duration.ofHours(1))
        );
        
        log.debug("Assigned event to {} windows: eventId={}", 
            windowedEvents.size(), event.getEventId());
        
        return windowedEvents;
    }
    
    /**
     * Sliding Window 할당
     */
    private List<WindowedEvent> assignSlidingWindows(PulseEvent event, Duration windowSize, Duration slideInterval) {
        List<WindowedEvent> windowedEvents = new ArrayList<>();
        Instant eventTime = event.getEventTime();
        
        // 현재 시간을 기준으로 가장 최근 Window 시작 시간 계산
        long slideMs = slideInterval.toMillis();
        long currentMs = System.currentTimeMillis();
        long alignedMs = (currentMs / slideMs) * slideMs;
        Instant alignedTime = Instant.ofEpochMilli(alignedMs);
        
        // 이벤트가 속할 수 있는 Window들 찾기
        for (int i = 0; i < 10; i++) { // 최대 10개 Window 확인
            Instant windowStart = alignedTime.minus(slideInterval.multipliedBy(i));
            Instant windowEnd = windowStart.plus(windowSize);
            
            // 이벤트가 이 Window에 속하는지 확인
            if (!eventTime.isBefore(windowStart) && eventTime.isBefore(windowEnd)) {
                Window window = Window.builder()
                    .type(WindowType.SLIDING)
                    .start(windowStart)
                    .end(windowEnd)
                    .size(windowSize)
                    .slide(slideInterval)
                    .build();
                
                WindowedEvent windowedEvent = WindowedEvent.builder()
                    .event(event)
                    .window(window)
                    .build();
                
                windowedEvents.add(windowedEvent);
            }
            
            // 이벤트 시간이 Window 시작 시간보다 훨씬 이전이면 중단
            if (eventTime.isBefore(windowStart.minus(windowSize))) {
                break;
            }
        }
        
        return windowedEvents;
    }
    
    /**
     * Tumbling Window 할당
     */
    private WindowedEvent assignTumblingWindow(PulseEvent event, Duration windowSize) {
        Instant eventTime = event.getEventTime();
        
        // Window 시작 시간 계산 (windowSize로 정렬)
        long windowSizeMs = windowSize.toMillis();
        long eventMs = eventTime.toEpochMilli();
        long windowStartMs = (eventMs / windowSizeMs) * windowSizeMs;
        
        Instant windowStart = Instant.ofEpochMilli(windowStartMs);
        Instant windowEnd = windowStart.plus(windowSize);
        
        Window window = Window.builder()
            .type(WindowType.TUMBLING)
            .start(windowStart)
            .end(windowEnd)
            .size(windowSize)
            .build();
        
        return WindowedEvent.builder()
            .event(event)
            .window(window)
            .build();
    }
}