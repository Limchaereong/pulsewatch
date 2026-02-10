package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.event.PartitionKeyGenerator;
import com.pulsewatch.common.event.PulseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 단계 2: Partition Key Grouping
 * 
 * 이벤트를 파티션 키로 그룹화
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventGrouper {
    
    private final PartitionKeyGenerator keyGenerator;
    
    /**
     * 파티션 키 생성
     */
    public String getPartitionKey(PulseEvent event) {
        String partitionKey = keyGenerator.generateKey(event);
        
        log.debug("Generated partition key: eventId={}, partitionKey={}", 
            event.getEventId(), partitionKey);
        
        return partitionKey;
    }
}