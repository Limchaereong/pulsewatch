package com.pulsewatch.api.repository;

import com.pulsewatch.api.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;

import java.time.Instant;
import java.util.List;

/**
 * Custom Incident Repository for complex queries
 */
public interface IncidentRepositoryCustom {
    
    /**
     * 모든 인덱스에서 상태별 카운트
     */
    long countByStatusAcrossAllIndices(IncidentStatus status);
    
    /**
     * 모든 인덱스에서 Severity별 카운트
     */
    long countBySeverityAcrossAllIndices(Severity severity);
    
    /**
     * 모든 인덱스에서 기간별 Incident 조회
     */
    List<Incident> findByDetectedAtBetweenAcrossAllIndices(Instant start, Instant end);
}
