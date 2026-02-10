package com.pulsewatch.api.controller;

import com.pulsewatch.api.dto.IncidentDTO;
import com.pulsewatch.api.dto.IncidentDetailDTO;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.api.service.IncidentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * IncidentController 테스트
 */
@WebMvcTest(IncidentController.class)
class IncidentControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private IncidentService incidentService;
    
    @Test
    void testGetIncidents() throws Exception {
        // Given
        IncidentDTO incident1 = createTestIncident("INC-001");
        IncidentDTO incident2 = createTestIncident("INC-002");
        
        Page<IncidentDTO> page = new PageImpl<>(
            Arrays.asList(incident1, incident2),
            PageRequest.of(0, 20),
            2
        );
        
        when(incidentService.searchIncidents(
            isNull(), isNull(), isNull(), any()
        )).thenReturn(page);
        
        // When & Then
        mockMvc.perform(get("/api/incidents")
                .param("page", "0")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(2));
    }
    
    @Test
    void testGetIncidentDetail() throws Exception {
        // Given
        IncidentDetailDTO incident = createTestIncidentDetail("INC-001");
        
        when(incidentService.getIncidentDetail("INC-001"))
            .thenReturn(incident);
        
        // When & Then
        mockMvc.perform(get("/api/incidents/INC-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.incidentId").value("INC-001"))
            .andExpect(jsonPath("$.serviceId").value("user-service"))
            .andExpect(jsonPath("$.severity").value("CRITICAL"));
    }
    
    @Test
    void testResolveIncident() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/incidents/INC-001/resolve")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"resolution\":\"Fixed by restarting service\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Incident resolved successfully"))
            .andExpect(jsonPath("$.incidentId").value("INC-001"));
    }
    
    private IncidentDTO createTestIncident(String incidentId) {
        return IncidentDTO.builder()
            .incidentId(incidentId)
            .serviceId("user-service")
            .apiName("/api/users")
            .patternType(PatternType.ERROR_SPIKE)
            .severity(Severity.CRITICAL)
            .status(IncidentStatus.OPEN)
            .detectedAt(Instant.now())
            .description("Test incident")
            .build();
    }
    
    private IncidentDetailDTO createTestIncidentDetail(String incidentId) {
        return IncidentDetailDTO.builder()
            .incidentId(incidentId)
            .serviceId("user-service")
            .apiName("/api/users")
            .patternType(PatternType.ERROR_SPIKE)
            .severity(Severity.CRITICAL)
            .status(IncidentStatus.OPEN)
            .detectedAt(Instant.now())
            .description("Test incident")
            .triggerMetrics(new HashMap<>())
            .build();
    }
}
