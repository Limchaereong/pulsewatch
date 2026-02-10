package com.pulsewatch.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;

/**
 * Window 모델
 * 
 * 시간 기반 윈도우 정보
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Window {
    
    private WindowType type;
    private Instant start;
    private Instant end;
    private Duration size;
    private Duration slide; // Sliding Window의 경우만 사용
    
    /**
     * 이전 Window 반환
     */
    public Window previous() {
        switch (type) {
            case SLIDING:
                return Window.builder()
                    .type(type)
                    .start(start.minus(slide))
                    .end(end.minus(slide))
                    .size(size)
                    .slide(slide)
                    .build();
            case TUMBLING:
                return Window.builder()
                    .type(type)
                    .start(start.minus(size))
                    .end(end.minus(size))
                    .size(size)
                    .build();
            default:
                throw new IllegalArgumentException("Unknown window type: " + type);
        }
    }
    
    /**
     * 이벤트가 이 Window에 속하는지 확인
     */
    public boolean contains(Instant eventTime) {
        return !eventTime.isBefore(start) && eventTime.isBefore(end);
    }
    
    /**
     * Window 식별자 생성
     */
    public String getId() {
        return String.format("%s_%d_%d", 
            type.name().toLowerCase(),
            start.toEpochMilli(),
            end.toEpochMilli()
        );
    }
}