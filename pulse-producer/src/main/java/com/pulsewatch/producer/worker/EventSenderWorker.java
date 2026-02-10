package com.pulsewatch.producer.worker;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.producer.buffer.LocalEventBuffer;
import com.pulsewatch.producer.kafka.KafkaEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Background Event Sender Worker
 * 
 * 주기적으로 버퍼에서 이벤트를 꺼내 Kafka로 전송
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventSenderWorker {
    
    private final LocalEventBuffer buffer;
    private final KafkaEventProducer producer;
    
    private static final int BATCH_SIZE = 100;
    
    /**
     * 100ms마다 버퍼에서 이벤트를 꺼내 전송
     */
    @Scheduled(fixedDelay = 100)
    public void sendEvents() {
        if (buffer.isEmpty()) {
            return;
        }
        
        List<PulseEvent> events = buffer.drain(BATCH_SIZE);
        
        if (!events.isEmpty()) {
            log.debug("Sending {} events from buffer", events.size());
            
            for (PulseEvent event : events) {
                try {
                    producer.send(event);
                } catch (Exception e) {
                    log.error("Failed to send event: {}", event.getEventId(), e);
                    // 실패한 이벤트는 버퍼에 다시 넣지 않음 (무한 루프 방지)
                }
            }
        }
    }
    
    /**
     * 1분마다 버퍼 상태 로깅
     */
    @Scheduled(fixedRate = 60000)
    public void logBufferStatus() {
        int size = buffer.size();
        double usageRatio = buffer.getUsageRatio();
        
        if (size > 0) {
            log.info("Buffer status: size={}, usage={:.2f}%", 
                size, usageRatio * 100);
        }
        
        if (usageRatio > 0.8) {
            log.warn("Buffer usage is high: {:.2f}%", usageRatio * 100);
        }
    }
}
