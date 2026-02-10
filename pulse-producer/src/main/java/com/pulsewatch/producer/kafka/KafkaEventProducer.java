package com.pulsewatch.producer.kafka;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PartitionKeyGenerator;
import com.pulsewatch.common.event.PulseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Event Producer
 * 
 * PulseEvent를 Kafka Topic으로 전송
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventProducer {
    
    private final KafkaTemplate<String, PulseEvent> kafkaTemplate;
    private final PartitionKeyGenerator partitionKeyGenerator = new PartitionKeyGenerator();
    
    /**
     * 이벤트를 Kafka로 비동기 전송
     * 
     * @param event PulseEvent
     */
    @Async
    public void send(PulseEvent event) {
        String topic = getTopicName(event.getEventType());
        String key = partitionKeyGenerator.generateKey(event);
        
        CompletableFuture<SendResult<String, PulseEvent>> future = 
            kafkaTemplate.send(topic, key, event);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.debug("Event sent successfully: eventId={}, topic={}, partition={}", 
                    event.getEventId(),
                    topic,
                    result.getRecordMetadata().partition());
            } else {
                log.error("Failed to send event: eventId={}, topic={}, error={}", 
                    event.getEventId(),
                    topic,
                    ex.getMessage());
            }
        });
    }
    
    /**
     * 이벤트 타입에 따라 Topic 이름 결정
     * 
     * @param eventType EventType
     * @return Topic 이름
     */
    private String getTopicName(EventType eventType) {
        switch (eventType) {
            case LOG:
                return "pulse-log-events";
            case METRIC:
                return "pulse-metric-events";
            case AUTH:
                return "pulse-auth-events";
            case ERROR:
                return "pulse-log-events";  // ERROR도 LOG Topic으로
            default:
                return "pulse-log-events";
        }
    }
}
