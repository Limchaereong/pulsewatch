package com.pulsewatch.producer.normalizer;

import com.pulsewatch.common.event.EventType;
import com.pulsewatch.common.event.PulseEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class EventNormalizerTest {
    
    private EventNormalizer normalizer;
    
    @BeforeEach
    void setUp() {
        normalizer = new EventNormalizer();
        ReflectionTestUtils.setField(normalizer, "serviceId", "test-service");
        ReflectionTestUtils.setField(normalizer, "nodeId", "test-node");
    }
    
    @Test
    void normalize_shouldCreatePulseEventFromHttpRequest() {
        // given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/api/users/123");
        request.addHeader("User-Agent", "Test-Agent");
        request.setRemoteAddr("127.0.0.1");
        
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);
        
        long latency = 150L;
        
        // when
        PulseEvent event = normalizer.normalize(request, response, latency);
        
        // then
        assertThat(event).isNotNull();
        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getEventTime()).isNotNull();
        assertThat(event.getServiceId()).isEqualTo("test-service");
        assertThat(event.getNodeId()).isEqualTo("test-node");
        assertThat(event.getEventType()).isEqualTo(EventType.LOG);
        assertThat(event.getApiName()).isEqualTo("/api/users/{id}");
        assertThat(event.getStatusCode()).isEqualTo(200);
        assertThat(event.getLatency()).isEqualTo(150L);
        assertThat(event.getAdditionalFields()).containsKey("method");
        assertThat(event.getAdditionalFields().get("method")).isEqualTo("GET");
    }
    
    @Test
    void normalize_shouldCreateErrorEventForErrorStatus() {
        // given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("POST");
        request.setRequestURI("/api/orders");
        
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(500);
        
        // when
        PulseEvent event = normalizer.normalize(request, response, 200L);
        
        // then
        assertThat(event.getEventType()).isEqualTo(EventType.ERROR);
        assertThat(event.getErrorCode()).isEqualTo("500");
        assertThat(event.getMessage()).isNotNull();
    }
    
    @Test
    void normalize_shouldNormalizeApiNameWithNumericId() {
        // given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users/12345/profile");
        
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);
        
        // when
        PulseEvent event = normalizer.normalize(request, response, 100L);
        
        // then
        assertThat(event.getApiName()).isEqualTo("/api/users/{id}/profile");
    }
    
    @Test
    void normalize_shouldNormalizeApiNameWithUuid() {
        // given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/orders/abc-def-123-456");
        
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);
        
        // when
        PulseEvent event = normalizer.normalize(request, response, 100L);
        
        // then
        assertThat(event.getApiName()).isEqualTo("/api/orders/{uuid}");
    }
    
    @Test
    void normalize_shouldRemoveQueryParameters() {
        // given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users?page=1&size=10");
        
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);
        
        // when
        PulseEvent event = normalizer.normalize(request, response, 100L);
        
        // then
        assertThat(event.getApiName()).isEqualTo("/api/users");
    }
}
