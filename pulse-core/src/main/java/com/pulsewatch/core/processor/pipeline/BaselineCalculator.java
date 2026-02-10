package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.core.model.BaselineState;
import com.pulsewatch.core.model.WindowState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Baseline Calculator
 * 
 * 과거 데이터를 기반으로 정상 상태의 기준선 계산
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BaselineCalculator {
    
    private final StateManager stateManager;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Value("${pulse.processing.baseline.history-days:7}")
    private int historyDays;
    
    @Value("${pulse.processing.baseline.min-samples:100}")
    private int minSamples;
    
    @Value("${pulse.processing.baseline.outlier-threshold:2.0}")
    private double outlierThreshold;
    
    /**
     * 매 시간 정각에 Baseline 계산
     */
    @Scheduled(cron = "0 0 * * * *")
    public void calculateBaselines() {
        log.info("Starting baseline calculation...");
        
        Set<String> partitionKeys = stateManager.getAllPartitionKeys();
        int calculatedCount = 0;
        
        for (String partitionKey : partitionKeys) {
            try {
                BaselineState baseline = calculateBaseline(partitionKey);
                if (baseline != null) {
                    calculatedCount++;
                }
            } catch (Exception e) {
                log.error("Failed to calculate baseline for partition: {}", partitionKey, e);
            }
        }
        
        log.info("Baseline calculation completed: {} partitions processed, {} baselines calculated", 
            partitionKeys.size(), calculatedCount);
    }
    
    /**
     * 특정 파티션의 Baseline 계산
     */
    public BaselineState calculateBaseline(String partitionKey) {
        // 과거 데이터 조회
        List<WindowState> historicalWindows = getHistoricalWindowStates(partitionKey);
        
        // 최소 샘플 수 확인
        if (historicalWindows.size() < minSamples) {
            log.debug("Insufficient samples for baseline calculation: partitionKey={}, samples={}", 
                partitionKey, historicalWindows.size());
            return null;
        }
        
        // 이상치 제거
        List<WindowState> filteredWindows = removeOutliers(historicalWindows);
        
        if (filteredWindows.size() < minSamples / 2) {
            log.warn("Too many outliers removed for baseline calculation: partitionKey={}, remaining={}", 
                partitionKey, filteredWindows.size());
            return null;
        }
        
        // Baseline 메트릭 계산
        BaselineState baseline = BaselineState.builder()
            .partitionKey(partitionKey)
            .calculatedAt(Instant.now())
            .sampleCount(filteredWindows.size())
            .avgErrorRate(calculateAverage(filteredWindows, WindowState::getErrorRate))
            .avgLatency(calculateAverage(filteredWindows, WindowState::getAvgLatency))
            .avgThroughput(calculateAverage(filteredWindows, WindowState::getThroughput))
            .stdErrorRate(calculateStandardDeviation(filteredWindows, WindowState::getErrorRate))
            .stdLatency(calculateStandardDeviation(filteredWindows, WindowState::getAvgLatency))
            .stdThroughput(calculateStandardDeviation(filteredWindows, WindowState::getThroughput))
            .confidence(calculateConfidence(filteredWindows.size()))
            .build();
        
        // Redis에 저장
        saveBaseline(partitionKey, baseline);
        
        log.debug("Baseline calculated: partitionKey={}, samples={}, avgErrorRate={:.4f}, avgLatency={:.2f}", 
            partitionKey, baseline.getSampleCount(), baseline.getAvgErrorRate(), baseline.getAvgLatency());
        
        return baseline;
    }
    
    /**
     * 과거 Window State 조회
     */
    private List<WindowState> getHistoricalWindowStates(String partitionKey) {
        // Redis에서 과거 데이터 조회 (간단한 구현)
        // 실제로는 Elasticsearch에서 조회하는 것이 더 효율적
        Set<String> keys = redisTemplate.keys("window:" + partitionKey + ":*");
        
        return keys.stream()
            .map(key -> (WindowState) redisTemplate.opsForValue().get(key))
            .filter(state -> state != null)
            .filter(state -> isWithinHistoryPeriod(state.getLastUpdated()))
            .collect(Collectors.toList());
    }
    
    /**
     * 히스토리 기간 내 데이터인지 확인
     */
    private boolean isWithinHistoryPeriod(Instant timestamp) {
        if (timestamp == null) return false;
        
        Instant cutoff = Instant.now().minus(Duration.ofDays(historyDays));
        return timestamp.isAfter(cutoff);
    }
    
    /**
     * 이상치 제거 (Z-Score 기반)
     */
    private List<WindowState> removeOutliers(List<WindowState> windows) {
        if (windows.size() < 10) {
            return windows; // 샘플이 적으면 이상치 제거 안함
        }
        
        // 에러율 기준 이상치 제거
        double avgErrorRate = calculateAverage(windows, WindowState::getErrorRate);
        double stdErrorRate = calculateStandardDeviation(windows, WindowState::getErrorRate);
        
        // 레이턴시 기준 이상치 제거
        double avgLatency = calculateAverage(windows, WindowState::getAvgLatency);
        double stdLatency = calculateStandardDeviation(windows, WindowState::getAvgLatency);
        
        return windows.stream()
            .filter(window -> {
                double errorRateZScore = Math.abs(window.getErrorRate() - avgErrorRate) / (stdErrorRate + 0.0001);
                double latencyZScore = Math.abs(window.getAvgLatency() - avgLatency) / (stdLatency + 0.0001);
                
                return errorRateZScore < outlierThreshold && latencyZScore < outlierThreshold;
            })
            .collect(Collectors.toList());
    }
    
    /**
     * 평균 계산
     */
    private double calculateAverage(List<WindowState> windows, java.util.function.ToDoubleFunction<WindowState> extractor) {
        return windows.stream()
            .mapToDouble(extractor)
            .average()
            .orElse(0.0);
    }
    
    /**
     * 표준편차 계산
     */
    private double calculateStandardDeviation(List<WindowState> windows, java.util.function.ToDoubleFunction<WindowState> extractor) {
        if (windows.size() < 2) return 0.0;
        
        double avg = calculateAverage(windows, extractor);
        double variance = windows.stream()
            .mapToDouble(extractor)
            .map(value -> Math.pow(value - avg, 2))
            .average()
            .orElse(0.0);
        
        return Math.sqrt(variance);
    }
    
    /**
     * 신뢰도 계산
     */
    private double calculateConfidence(int sampleCount) {
        // 샘플 수가 많을수록 신뢰도 높음
        return Math.min(1.0, (double) sampleCount / (minSamples * 2));
    }
    
    /**
     * Baseline 저장
     */
    private void saveBaseline(String partitionKey, BaselineState baseline) {
        String key = "baseline:" + partitionKey;
        redisTemplate.opsForValue().set(key, baseline, Duration.ofDays(historyDays));
    }
    
    /**
     * Baseline 조회
     */
    public BaselineState getBaseline(String partitionKey) {
        String key = "baseline:" + partitionKey;
        return (BaselineState) redisTemplate.opsForValue().get(key);
    }
}