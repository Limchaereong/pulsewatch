package com.pulsewatch.common.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PartitionKeyGeneratorTest {
    
    private PartitionKeyGenerator generator;
    
    @BeforeEach
    void setUp() {
        generator = new PartitionKeyGenerator();
    }
    
    @Test
    void generateKey_withLogEvent_shouldReturnServiceAndApiKey() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.LOG)
            .serviceId("user-service")
            .apiName("/api/users/123")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("user-service:/api/users/{id}");
    }
    
    @Test
    void generateKey_withErrorEvent_shouldReturnServiceAndApiKey() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.ERROR)
            .serviceId("order-service")
            .apiName("/api/orders/abc-def-123-456-789")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("order-service:/api/orders/{uuid}");
    }
    
    @Test
    void generateKey_withMetricEvent_shouldReturnNodeKey() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.METRIC)
            .serviceId("user-service")
            .nodeId("user-service-pod-1")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("node:user-service-pod-1");
    }
    
    @Test
    void generateKey_withAuthEvent_shouldReturnUserKey() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.AUTH)
            .serviceId("auth-service")
            .userId("user123")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("user:user123");
    }
    
    @Test
    void generateKey_withAuthEventAndNoUserId_shouldReturnAnonymous() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.AUTH)
            .serviceId("auth-service")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("user:anonymous");
    }
    
    @Test
    void generateKey_withNullEvent_shouldThrowException() {
        // when & then
        assertThatThrownBy(() -> generator.generateKey(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Event cannot be null");
    }
    
    @Test
    void normalizeApiName_withNumericId_shouldReplaceWithPlaceholder() {
        // given
        PulseEvent event = PulseEvent.builder()
            .eventType(EventType.LOG)
            .serviceId("user-service")
            .apiName("/api/users/12345/profile")
            .build();
        
        // when
        String key = generator.generateKey(event);
        
        // then
        assertThat(key).isEqualTo("user-service:/api/users/{id}/profile");
    }
}
