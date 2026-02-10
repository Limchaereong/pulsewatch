package com.pulsewatch.alert.consumer;

import com.pulsewatch.alert.elasticsearch.ElasticsearchWriter;
import com.pulsewatch.common.model.Incident;
import com.pulsewatch.alert.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Incident Consumer
 * 
 * pulse-core에서 생성된 Incident를 수신하여 알림 전송 및 저장
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IncidentConsumer {
    
    private final AlertService alertService;
    private final ElasticsearchWriter elasticsearchWriter;
    
    /**
     * pulse-incidents 토픽에서 Incident 수신
     */
    @KafkaListener(topics = "pulse-incidents", groupId = "pulse-alert-processor")
    public void consumeIncident(
            @Payload Incident incident,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("Received incident: incidentId={}, severity={}, serviceId={}, topic={}, partition={}, offset={}", 
            incident.getIncidentId(), incident.getSeverity(), incident.getServiceId(), 
            topic, partition, offset);
        
        try {
            // 1. Elasticsearch에 저장
            elasticsearchWriter.writeIncident(incident);
            
            // 2. 알림 전송
            alertService.sendAlert(incident);
            
            log.debug("Incident processed successfully: {}", incident.getIncidentId());
            
        } catch (Exception e) {
            log.error("Failed to process incident: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
            
            // Failed incidents are logged for monitoring
        }
    }
}