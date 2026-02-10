package com.pulsewatch.api.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Check API Controller
 */
@Slf4j
@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthCheckController {
    
    private final ElasticsearchTemplate elasticsearchTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 전체 Health Check
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());
        
        // Elasticsearch Health
        try {
            boolean esHealthy = elasticsearchTemplate.indexOps(com.pulsewatch.api.model.Incident.class).exists();
            health.put("elasticsearch", esHealthy ? "UP" : "DOWN");
        } catch (Exception e) {
            health.put("elasticsearch", "DOWN");
            log.error("Elasticsearch health check failed", e);
        }
        
        // Redis Health
        try {
            redisTemplate.opsForValue().set("health:check", "ok");
            String value = (String) redisTemplate.opsForValue().get("health:check");
            health.put("redis", "ok".equals(value) ? "UP" : "DOWN");
        } catch (Exception e) {
            health.put("redis", "DOWN");
            log.error("Redis health check failed", e);
        }
        
        return ResponseEntity.ok(health);
    }
    
    /**
     * Readiness Probe
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, String>> getReadiness() {
        return ResponseEntity.ok(Map.of(
            "status", "READY",
            "timestamp", Instant.now().toString()
        ));
    }
    
    /**
     * Liveness Probe
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, String>> getLiveness() {
        return ResponseEntity.ok(Map.of(
            "status", "ALIVE",
            "timestamp", Instant.now().toString()
        ));
    }
}
