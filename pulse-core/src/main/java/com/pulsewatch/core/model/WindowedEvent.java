package com.pulsewatch.core.model;

import com.pulsewatch.common.event.PulseEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Window에 할당된 이벤트
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WindowedEvent {
    
    private PulseEvent event;
    private Window window;
    private String partitionKey;
    
    /**
     * 편의 생성자
     */
    public WindowedEvent(PulseEvent event, Window window) {
        this.event = event;
        this.window = window;
    }
}