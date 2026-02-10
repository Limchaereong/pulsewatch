package com.pulsewatch.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Baseline 상태 정보
 * 
 * 과거 데이터를 기반으로 계산된 정상 상태의 기준선
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaselineState {
    
    private String partitionKey;
    private Instant calculatedAt;
    private int sampleCount;
    private double confidence;
    
    // 평균 메트릭
    private double avgErrorRate;
    private double avgLatency;
    private double avgThroughput;
    
    // 표준편차
    private double stdErrorRate;
    private double stdLatency;
    private double stdThroughput;
    
    // 백분위수 (선택적)
    private double p50ErrorRate;
    private double p95ErrorRate;
    private double p50Latency;
    private double p95Latency;
    
    /**
     * 현재 값이 정상 범위 내인지 확인
     */
    public boolean isWithinNormalRange(double currentValue, double baselineAvg, double baselineStd, double threshold) {
        double lowerBound = baselineAvg - (threshold * baselineStd);
        double upperBound = baselineAvg + (threshold * baselineStd);
        
        return currentValue >= lowerBound && currentValue <= upperBound;
    }
    
    /**
     * 에러율이 정상 범위 내인지 확인
     */
    public boolean isErrorRateNormal(double currentErrorRate, double threshold) {
        return isWithinNormalRange(currentErrorRate, avgErrorRate, stdErrorRate, threshold);
    }
    
    /**
     * 레이턴시가 정상 범위 내인지 확인
     */
    public boolean isLatencyNormal(double currentLatency, double threshold) {
        return isWithinNormalRange(currentLatency, avgLatency, stdLatency, threshold);
    }
    
    /**
     * 처리량이 정상 범위 내인지 확인
     */
    public boolean isThroughputNormal(double currentThroughput, double threshold) {
        return isWithinNormalRange(currentThroughput, avgThroughput, stdThroughput, threshold);
    }
}