package com.pulsewatch.alert.elasticsearch;

import com.pulsewatch.common.model.Incident;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

/**
 * Elasticsearch Writer
 * 
 * Incident를 Elasticsearch에 저장
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ElasticsearchWriter {
    
    private final ElasticsearchTemplate elasticsearchTemplate;
    
    /**
     * Incident를 Elasticsearch에 저장
     */
    @Async
    public CompletableFuture<Void> writeIncident(Incident incident) {
        try {
            String indexName = generateIndexName("pulse-incidents", incident.getDetectedAt());
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indexName);
            
            // 인덱스가 없으면 생성
            createIndexIfNotExists(indexCoordinates);
            
            // Document 저장
            elasticsearchTemplate.save(incident, indexCoordinates);
            
            log.info("Incident written to Elasticsearch: index={}, incidentId={}", 
                indexName, incident.getIncidentId());
                
        } catch (Exception e) {
            log.error("Failed to write incident to Elasticsearch: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Window State를 Elasticsearch에 저장 (메트릭용)
     */
    @Async
    public CompletableFuture<Void> writeMetrics(String partitionKey, Object windowState) {
        try {
            String indexName = generateIndexName("pulse-metrics", java.time.Instant.now());
            IndexCoordinates indexCoordinates = IndexCoordinates.of(indexName);
            
            // 인덱스가 없으면 생성
            createIndexIfNotExists(indexCoordinates);
            
            // Document 저장
            elasticsearchTemplate.save(windowState, indexCoordinates);
            
            log.debug("Metrics written to Elasticsearch: index={}, partitionKey={}", 
                indexName, partitionKey);
                
        } catch (Exception e) {
            log.error("Failed to write metrics to Elasticsearch: partitionKey={}, error={}", 
                partitionKey, e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * 인덱스 이름 생성 (날짜 기반)
     */
    private String generateIndexName(String prefix, java.time.Instant timestamp) {
        LocalDate date = LocalDate.ofInstant(timestamp, ZoneOffset.UTC);
        return String.format("%s-%s", prefix, date.format(DateTimeFormatter.ISO_DATE));
    }
    
    /**
     * 인덱스가 없으면 생성
     */
    private void createIndexIfNotExists(IndexCoordinates indexCoordinates) {
        try {
            IndexOperations indexOps = elasticsearchTemplate.indexOps(indexCoordinates);
            
            if (!indexOps.exists()) {
                // 인덱스 설정
                Document settings = Document.create()
                    .append("number_of_shards", 1)
                    .append("number_of_replicas", 1)
                    .append("refresh_interval", "5s");
                
                indexOps.create(settings);
                
                // 매핑 설정 (기본 매핑 사용)
                indexOps.putMapping();
                
                log.info("Created Elasticsearch index: {}", indexCoordinates.getIndexName());
            }
            
        } catch (Exception e) {
            log.warn("Failed to create index: {}, error={}", 
                indexCoordinates.getIndexName(), e.getMessage());
        }
    }
}