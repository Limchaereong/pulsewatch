package com.pulsewatch.core.consumer;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.core.processor.EventProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka Event Consumer
 * 
 * Kafka에서 이벤트를 수신하여 처리 파이프라인으로 전달
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {
    
    private final EventProcessor eventProcessor;
    
    /**
     * pulse-log-events 토픽 Consumer
     */
    @KafkaListener(topics = "pulse-log-events", groupId = "pulse-stream-processor")
    public void consumeLogEvents(
            @Payload PulseEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.debug("Received log event: eventId={}, topic={}, partition={}, offset={}", 
            event.getEventId(), topic, partition, offset);
        
        try {
            eventProcessor.process(event);
            log.debug("Successfully processed event: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to process event: eventId={}, error={}", 
                event.getEventId(), e.getMessage(), e);
            // Failed events are logged for manual review
        }
    }
    
    /**
     * pulse-metric-events 토픽 Consumer
     */
    @KafkaListener(topics = "pulse-metric-events", groupId = "pulse-stream-processor")
    public void consumeMetricEvents(
            @Payload PulseEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.debug("Received metric event: eventId={}, topic={}, partition={}, offset={}", 
            event.getEventId(), topic, partition, offset);
        
        try {
            eventProcessor.process(event);
        } catch (Exception e) {
            log.error("Failed to process metric event: eventId={}, error={}", 
                event.getEventId(), e.getMessage(), e);
        }
    }
    
    /**
     * pulse-auth-events 토픽 Consumer
     */
    @KafkaListener(topics = "pulse-auth-events", groupId = "pulse-stream-processor")
    public void consumeAuthEvents(
            @Payload PulseEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.debug("Received auth event: eventId={}, topic={}, partition={}, offset={}", 
            event.getEventId(), topic, partition, offset);
        
        try {
            eventProcessor.process(event);
        } catch (Exception e) {
            log.error("Failed to process auth event: eventId={}, error={}", 
                event.getEventId(), e.getMessage(), e);
        }
    }
}