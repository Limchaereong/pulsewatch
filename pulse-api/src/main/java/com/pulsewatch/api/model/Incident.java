package com.pulsewatch.api.model;

import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.common.model.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;
import java.util.Map;

/**
 * Incident 모델 (Elasticsearch Document)
 * pulse-common의 Incident를 확장하여 Elasticsearch 어노테이션 추가
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "pulse-incidents-#{T(java.time.LocalDate).now().toString()}")
public class Incident {
    
    @Id
    private String incidentId;
    
    @Field(type = FieldType.Keyword)
    private String serviceId;
    
    @Field(type = FieldType.Keyword)
    private String apiName;
    
    @Field(type = FieldType.Keyword)
    private PatternType patternType;
    
    @Field(type = FieldType.Keyword)
    private Severity severity;
    
    @Field(type = FieldType.Keyword)
    private IncidentStatus status;
    
    @Field(type = FieldType.Date)
    private Instant detectedAt;
    
    @Field(type = FieldType.Date)
    private Instant resolvedAt;
    
    @Field(type = FieldType.Text)
    private String description;
    
    @Field(type = FieldType.Object)
    private Map<String, Object> triggerMetrics;
    
    // 추가 정보
    @Field(type = FieldType.Keyword)
    private String assignedTo;
    
    @Field(type = FieldType.Text)
    private String resolution;
    
    @Field(type = FieldType.Integer)
    private Integer escalationLevel;
    
    /**
     * pulse-common의 Incident를 Elasticsearch Incident로 변환
     */
    public static Incident from(com.pulsewatch.common.model.Incident commonIncident) {
        return Incident.builder()
            .incidentId(commonIncident.getIncidentId())
            .serviceId(commonIncident.getServiceId())
            .apiName(commonIncident.getApiName())
            .patternType(commonIncident.getPatternType())
            .severity(commonIncident.getSeverity())
            .status(commonIncident.getStatus())
            .detectedAt(commonIncident.getDetectedAt())
            .resolvedAt(commonIncident.getResolvedAt())
            .description(commonIncident.getDescription())
            .triggerMetrics(commonIncident.getTriggerMetrics())
            .assignedTo(commonIncident.getAssignedTo())
            .resolution(commonIncident.getResolution())
            .escalationLevel(commonIncident.getEscalationLevel())
            .build();
    }
    
    /**
     * Elasticsearch Incident를 pulse-common의 Incident로 변환
     */
    public com.pulsewatch.common.model.Incident toCommon() {
        return com.pulsewatch.common.model.Incident.builder()
            .incidentId(this.incidentId)
            .serviceId(this.serviceId)
            .apiName(this.apiName)
            .patternType(this.patternType)
            .severity(this.severity)
            .status(this.status)
            .detectedAt(this.detectedAt)
            .resolvedAt(this.resolvedAt)
            .description(this.description)
            .triggerMetrics(this.triggerMetrics)
            .assignedTo(this.assignedTo)
            .resolution(this.resolution)
            .escalationLevel(this.escalationLevel)
            .build();
    }
}
