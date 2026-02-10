package com.pulsewatch.api.repository;

import com.pulsewatch.api.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Incident Elasticsearch Repository
 */
@Repository
public interface IncidentRepository extends ElasticsearchRepository<Incident, String>, IncidentRepositoryCustom {
    
    /**
     * 상태별 Incident 조회
     */
    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);
    
    /**
     * Severity별 Incident 조회
     */
    Page<Incident> findBySeverity(Severity severity, Pageable pageable);
    
    /**
     * 서비스별 Incident 조회
     */
    Page<Incident> findByServiceId(String serviceId, Pageable pageable);
    
    /**
     * 복합 조건 조회
     */
    Page<Incident> findByServiceIdAndStatusAndSeverity(
        String serviceId, 
        IncidentStatus status, 
        Severity severity, 
        Pageable pageable
    );
    
    /**
     * 기간별 Incident 조회
     */
    List<Incident> findByDetectedAtBetween(Instant start, Instant end);
    
    /**
     * 상태별 카운트
     */
    long countByStatus(IncidentStatus status);
    
    /**
     * Severity별 카운트
     */
    long countBySeverity(Severity severity);
    
    /**
     * 서비스별 카운트
     */
    long countByServiceId(String serviceId);
}
