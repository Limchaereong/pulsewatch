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
 * Latency Degradation Detector
 * 
 * 레이턴시 성능 저하 패턴 감지
 */
@Slf4j
@Component
public class LatencyDegradationDetector implements PatternDetector {
    
    @Value("${pulse.processing.patterns.latency-degradation.threshold:1.5}")
    private double threshold;
    
    @Value("${pulse.processing.patterns.latency-degradation.min-latency:100}")
    private double minLatency;
    
    @Override
    public DetectedPattern detect(WindowState current, WindowState previous, BaselineState baseline) {
        double currentLatency = current.getAvgLatency();
        
        // 최소 레이턴시 확인
        if (currentLatency <= minLatency) {
            return null;
        }
        
        // 최소 요청 수 확인 (통계적 유의성)
        if (current.getTotalCount() < 10) {
            return null;
        }
        
        // 이전 Window와 비교
        if (previous != null && previous.getLatencyCount() > 0) {
            double previousLatency = previous.getAvgLatency();
            
            // 이전 레이턴시가 너무 낮으면 비교 의미 없음
            if (previousLatency < minLatency) {
                return null;
            }
            
            double changeRatio = currentLatency / previousLatency;
            
            if (changeRatio >= threshold) {
                double confidence = calculateConfidence(changeRatio, threshold, currentLatency);
                
                return DetectedPattern.builder()
                    .patternType(PatternType.LATENCY_DEGRADATION)
                    .confidence(confidence)
                    .currentValue(currentLatency)
                    .previousValue(previousLatency)
                    .changeRatio(changeRatio)
                    .threshold(threshold)
                    .detectedAt(Instant.now())
                    .description(String.format("Average latency increased from %.0fms to %.0fms (%.1fx increase)", 
                        previousLatency, currentLatency, changeRatio))
                    .build();
            }
        }
        
        return null;
    }
    
    /**
     * 신뢰도 계산
     */
    private double calculateConfidence(double changeRatio, double threshold, double currentLatency) {
        // 변화율과 절대값을 모두 고려
        double ratioConfidence = Math.min(1.0, (changeRatio - threshold) / threshold + 0.5);
        
        // 절대 레이턴시가 높을수록 신뢰도 증가
        double absoluteConfidence = Math.min(1.0, currentLatency / 1000.0); // 1초 기준
        
        // 두 신뢰도의 평균
        double confidence = (ratioConfidence + absoluteConfidence) / 2.0;
        
        return Math.max(0.0, Math.min(1.0, confidence));
    }
}