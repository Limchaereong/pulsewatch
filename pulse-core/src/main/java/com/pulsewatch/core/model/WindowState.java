package com.pulsewatch.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Window 상태 정보
 * 
 * Window 내의 집계된 메트릭 정보
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WindowState {
    
    private Window window;
    private String partitionKey;
    private Instant lastUpdated;
    
    // 기본 카운트
    private long totalCount;
    private long errorCount;
    private long successCount;
    
    // 레이턴시 메트릭
    private long totalLatency;
    private long latencyCount;
    private double avgLatency;
    private double minLatency = Double.MAX_VALUE;
    private double maxLatency = Double.MIN_VALUE;
    private List<Long> latencies = new ArrayList<>();
    
    // 계산된 메트릭
    private double errorRate;
    private double throughput; // requests per second
    
    // 백분위수 (계산 시점에 산출)
    private double latencyP50;
    private double latencyP95;
    private double latencyP99;
    
    public WindowState(Window window) {
        this.window = window;
        this.lastUpdated = Instant.now();
    }
    
    /**
     * 총 요청 수 증가
     */
    public void incrementTotalCount() {
        this.totalCount++;
    }
    
    /**
     * 에러 수 증가
     */
    public void incrementErrorCount() {
        this.errorCount++;
    }
    
    /**
     * 성공 수 증가
     */
    public void incrementSuccessCount() {
        this.successCount++;
    }
    
    /**
     * 레이턴시 추가
     */
    public void addLatency(long latency) {
        this.totalLatency += latency;
        this.latencyCount++;
        this.latencies.add(latency);
        
        if (latency < minLatency) {
            this.minLatency = latency;
        }
        if (latency > maxLatency) {
            this.maxLatency = latency;
        }
    }
    
    /**
     * 계산된 메트릭 업데이트
     */
    public void updateCalculatedMetrics() {
        // Error Rate 계산
        if (totalCount > 0) {
            this.errorRate = (double) errorCount / totalCount;
        }
        
        // Average Latency 계산
        if (latencyCount > 0) {
            this.avgLatency = (double) totalLatency / latencyCount;
        }
        
        // Throughput 계산 (requests per second)
        if (window != null) {
            long windowSizeSeconds = window.getSize().getSeconds();
            if (windowSizeSeconds > 0) {
                this.throughput = (double) totalCount / windowSizeSeconds;
            }
        }
        
        // 백분위수 계산
        calculatePercentiles();
        
        this.lastUpdated = Instant.now();
    }
    
    /**
     * 백분위수 계산
     */
    private void calculatePercentiles() {
        if (latencies.isEmpty()) {
            return;
        }
        
        List<Long> sortedLatencies = new ArrayList<>(latencies);
        sortedLatencies.sort(Long::compareTo);
        
        int size = sortedLatencies.size();
        
        // P50 (Median)
        this.latencyP50 = getPercentile(sortedLatencies, 0.5);
        
        // P95
        this.latencyP95 = getPercentile(sortedLatencies, 0.95);
        
        // P99
        this.latencyP99 = getPercentile(sortedLatencies, 0.99);
    }
    
    /**
     * 백분위수 값 계산
     */
    private double getPercentile(List<Long> sortedValues, double percentile) {
        if (sortedValues.isEmpty()) {
            return 0.0;
        }
        
        int index = (int) Math.ceil(percentile * sortedValues.size()) - 1;
        index = Math.max(0, Math.min(index, sortedValues.size() - 1));
        
        return sortedValues.get(index).doubleValue();
    }
}