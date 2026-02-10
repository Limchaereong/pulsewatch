package com.pulsewatch.common.event;

import java.util.Optional;

/**
 * Kafka Partition Key 생성기
 * 
 * Partition Key는 같은 키를 가진 이벤트들이 같은 파티션으로 전송되도록 보장합니다.
 * 이를 통해 순서 보장 및 효율적인 집계가 가능합니다.
 */
public class PartitionKeyGenerator {
    
    /**
     * 이벤트 타입에 따라 적절한 Partition Key 생성
     * 
     * @param event PulseEvent
     * @return Partition Key
     */
    public String generateKey(PulseEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        
        switch (event.getEventType()) {
            case LOG:
            case ERROR:
                // API 단위 판단을 위한 키
                return event.getServiceId() + ":" + 
                       normalizeApiName(event.getApiName());
                       
            case METRIC:
                // 노드 단위 판단을 위한 키
                return "node:" + event.getNodeId();
                
            case AUTH:
                // 사용자 단위 판단을 위한 키
                return "user:" + 
                       Optional.ofNullable(event.getUserId())
                               .orElse("anonymous");
                       
            default:
                return event.getServiceId();
        }
    }
    
    /**
     * API 이름 정규화
     * 
     * 동적 경로 파라미터를 플레이스홀더로 변환
     * 예: /api/users/123 -> /api/users/{id}
     *     /api/orders/abc-def-123 -> /api/orders/{uuid}
     * 
     * @param apiName 원본 API 이름
     * @return 정규화된 API 이름
     */
    private String normalizeApiName(String apiName) {
        if (apiName == null) {
            return "default";
        }
        
        // 숫자로만 구성된 경로 파라미터 -> {id}
        String normalized = apiName.replaceAll("/\\d+", "/{id}");
        
        // UUID 형식 경로 파라미터 (하이픈 포함 영숫자) -> {uuid}
        normalized = normalized.replaceAll("/[a-zA-Z0-9]+-[a-zA-Z0-9-]+", "/{uuid}");
        
        // 긴 영숫자 문자열 -> {param}
        normalized = normalized.replaceAll("/[a-zA-Z0-9]{20,}", "/{param}");
        
        return normalized;
    }
}
