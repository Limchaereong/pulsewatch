package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.core.model.BaselineState;
import com.pulsewatch.core.model.DetectedPattern;
import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.core.model.WindowState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Cascading Failure Detector
 * 
 * 연쇄 장애 패턴 감지
 * 에러율과 레이턴시가 동시에 급증하는 경우
 */
@Slf4j
@Component
public class CascadingFailureDetector implements PatternDetector {
    
    @Value("${pulse.processing.patterns.cascading-failure.error-threshold:1.5}")
    private double errorThreshold;
    
    @Value("${pulse.processing.patterns.cascading-failure.latency-threshold:1.5}")
    private double latencyThreshold;
    
    @Value("${pulse.processing.patterns.cascading-failure.min-error-rate:0.02}")
    private double minErrorRate;
    
    @Value("${pulse.processing.patterns.cascading-failure.min-latency:200}")
    private double minLatency;
    
    @Override
    public DetectedPattern detect(WindowState current, WindowState previous, BaselineState baseline) {
        double currentErrorRate = current.getErrorRate();
        double currentLatency = current.getAvgLatency();
        
        // 최소 임계치 확인
        if (currentErrorRate <= minErrorRate || currentLatency <= minLatency) {
            return null;
        }
        
        // 최소 요청 수 확인
        if (current.getTotalCount() < 20) {
            return null;
        }
        
        // 이전 Window와 비교
        if (previous != null && previous.getTotalCount() > 0 && previous.getLatencyCount() > 0) {
            double previousErrorRate = previous.getErrorRate();
            double previousLatency = previous.getAvgLatency();
            
            double errorChangeRatio = currentErrorRate / (previousErrorRate + 0.0001);
            double latencyChangeRatio = currentLatency / Math.max(previousLatency, minLatency);
            
            // 에러율과 레이턴시가 모두 임계치를 넘어야 함
            if (errorChangeRatio >= errorThreshold && latencyChangeRatio >= latencyThreshold) {
                double confidence = calculateConfidence(errorChangeRatio, latencyChangeRatio, 
                    currentErrorRate, currentLatency);
                
                return DetectedPattern.builder()
                    .patternType(PatternType.CASCADING_FAILURE)
                    .confidence(confidence)
                    .currentValue(currentErrorRate + currentLatency / 1000.0) // 복합 지표
                    .previousValue(previousErrorRate + previousLatency / 1000.0)
                    .changeRatio((errorChangeRatio + latencyChangeRatio) / 2.0)
                    .threshold((errorThreshold + latencyThreshold) / 2.0)
                    .detectedAt(Instant.now())
                    .description(String.format("Cascading failure detected: Error rate %.2f%% → %.2f%% (%.1fx), Latency %.0fms → %.0fms (%.1fx)", 
                        previousErrorRate * 100, currentErrorRate * 100, errorChangeRatio,
                        previousLatency, currentLatency, latencyChangeRatio))
                    .build();
            }
        }
        
        return null;
    }
    
    /**
     * 신뢰도 계산
     */
    private double calculateConfidence(double errorChangeRatio, double latencyChangeRatio, 
                                     double currentErrorRate, double currentLatency) {
        // 변화율 기반 신뢰도
        double errorRatioConfidence = Math.min(1.0, (errorChangeRatio - errorThreshold) / errorThreshold + 0.5);
        double latencyRatioConfidence = Math.min(1.0, (latencyChangeRatio - latencyThreshold) / latencyThreshold + 0.5);
        
        // 절대값 기반 신뢰도
        double errorAbsoluteConfidence = Math.min(1.0, currentErrorRate / 0.1); // 10% 기준
        double latencyAbsoluteConfidence = Math.min(1.0, currentLatency / 2000.0); // 2초 기준
        
        // 모든 신뢰도의 평균 (연쇄 장애는 모든 지표가 중요)
        double confidence = (errorRatioConfidence + latencyRatioConfidence + 
                           errorAbsoluteConfidence + latencyAbsoluteConfidence) / 4.0;
        
        return Math.max(0.0, Math.min(1.0, confidence));
    }
}