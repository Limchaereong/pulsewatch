package com.pulsewatch.api.repository;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.json.JsonData;
import com.pulsewatch.api.model.Incident;
import com.pulsewatch.common.model.IncidentStatus;
import com.pulsewatch.common.model.Severity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Custom Incident Repository Implementation
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class IncidentRepositoryImpl implements IncidentRepositoryCustom {
    
    private final ElasticsearchOperations elasticsearchOperations;
    
    private static final String INDEX_PATTERN = "pulse-incidents-*";
    
    @Override
    public long countByStatusAcrossAllIndices(IncidentStatus status) {
        try {
            // 오늘 발생한 것 중에서 카운트
            Instant startOfDay = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant endOfDay = LocalDate.now().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            
            List<Incident> todayIncidents = findByDetectedAtBetweenAcrossAllIndices(startOfDay, endOfDay);
            
            return todayIncidents.stream()
                .filter(incident -> incident.getStatus() == status)
                .count();
        } catch (Exception e) {
            log.error("Error counting by status across all indices: {}", e.getMessage());
            return 0;
        }
    }
    
    @Override
    public long countBySeverityAcrossAllIndices(Severity severity) {
        try {
            // 오늘 발생한 것 중에서 카운트
            Instant startOfDay = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant endOfDay = LocalDate.now().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            
            List<Incident> todayIncidents = findByDetectedAtBetweenAcrossAllIndices(startOfDay, endOfDay);
            
            return todayIncidents.stream()
                .filter(incident -> incident.getSeverity() == severity)
                .count();
        } catch (Exception e) {
            log.error("Error counting by severity across all indices: {}", e.getMessage());
            return 0;
        }
    }
    
    @Override
    public List<Incident> findByDetectedAtBetweenAcrossAllIndices(Instant start, Instant end) {
        try {
            Query query = Query.of(q -> q
                .range(r -> r
                    .field("detectedAt")
                    .gte(JsonData.of(start.toEpochMilli()))
                    .lte(JsonData.of(end.toEpochMilli()))
                )
            );
            
            NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(query)
                .withMaxResults(10000)
                .build();
            
            SearchHits<Incident> searchHits = elasticsearchOperations.search(
                searchQuery,
                Incident.class,
                elasticsearchOperations.getIndexCoordinatesFor(Incident.class)
            );
            
            return searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error finding by detected at between across all indices: {}", e.getMessage());
            return List.of();
        }
    }
}
