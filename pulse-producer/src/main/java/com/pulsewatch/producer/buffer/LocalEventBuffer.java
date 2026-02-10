package com.pulsewatch.producer.buffer;

import com.pulsewatch.common.event.PulseEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Local Event Buffer
 * 
 * 메모리 기반 버퍼로 이벤트를 임시 저장
 * Kafka 전송 실패 시 재시도를 위한 버퍼
 */
@Slf4j
@Component
public class LocalEventBuffer {
    
    private static final int BUFFER_CAPACITY = 10000;
    
    private final BlockingQueue<PulseEvent> buffer = 
        new ArrayBlockingQueue<>(BUFFER_CAPACITY);
    
    /**
     * 이벤트를 버퍼에 추가
     * 
     * @param event PulseEvent
     * @return 성공 여부
     */
    public boolean offer(PulseEvent event) {
        boolean success = buffer.offer(event);
        
        if (!success) {
            log.warn("Buffer is full. Event dropped: {}", event.getEventId());
        }
        
        return success;
    }
    
    /**
     * 버퍼에서 이벤트 하나 꺼내기
     * 
     * @return PulseEvent (없으면 null)
     */
    public PulseEvent poll() {
        return buffer.poll();
    }
    
    /**
     * 버퍼에서 여러 이벤트 꺼내기
     * 
     * @param maxElements 최대 개수
     * @return 이벤트 리스트
     */
    public List<PulseEvent> drain(int maxElements) {
        List<PulseEvent> events = new ArrayList<>();
        buffer.drainTo(events, maxElements);
        return events;
    }
    
    /**
     * 현재 버퍼 크기
     * 
     * @return 버퍼에 있는 이벤트 개수
     */
    public int size() {
        return buffer.size();
    }
    
    /**
     * 버퍼가 비어있는지 확인
     * 
     * @return 비어있으면 true
     */
    public boolean isEmpty() {
        return buffer.isEmpty();
    }
    
    /**
     * 버퍼 사용률 (0.0 ~ 1.0)
     * 
     * @return 사용률
     */
    public double getUsageRatio() {
        return (double) buffer.size() / BUFFER_CAPACITY;
    }
}
