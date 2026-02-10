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
 * Throughput Drop Detector
 * 
 * 처리량 급감 패턴 감지
 */
@Slf4j
@Component
public class ThroughputDropDetector implements PatternDetector {
    
    @Value("${pulse.processing.patterns.throughput-drop.threshold:0.5}")
    private double threshold; // 50% 이하로 떨어지면 감지
    
    @Value("${pulse.processing.patterns.throughput-drop.min-throughput:1.0}")
    private double minThroughput;
    
    @Override
    public DetectedPattern detect(WindowState current, WindowState previous, BaselineState baseline) {
        double currentThroughput = current.getThroughput();
        
        // 이전 Window와 비교
        if (previous != null && previous.getTotalCount() > 0) {
            double previousThroughput = previous.getThroughput();
            
            // 이전 처리량이 너무 낮으면 비교 의미 없음
            if (previousThroughput < minThroughput) {
                return null;
            }
            
            double changeRatio = currentThroughput / previousThroughput;
            
            if (changeRatio <= threshold) {
                double confidence = calculateConfidence(changeRatio, threshold, previousThroughput);
                
                return DetectedPattern.builder()
                    .patternType(PatternType.THROUGHPUT_DROP)
                    .confidence(confidence)
                    .currentValue(currentThroughput)
                    .previousValue(previousThroughput)
                    .changeRatio(changeRatio)
                    .threshold(threshold)
                    .detectedAt(Instant.now())
                    .description(String.format("Throughput dropped from %.1f req/s to %.1f req/s (%.1f%% decrease)", 
                        previousThroughput, currentThroughput, (1 - changeRatio) * 100))
                    .build();
            }
        }
        
        return null;
    }
    
    /**
     * 신뢰도 계산
     */
    private double calculateConfidence(double changeRatio, double threshold, double previousThroughput) {
        // 감소율이 클수록 신뢰도 높음
        double dropRatio = 1 - changeRatio;
        double ratioConfidence = Math.min(1.0, dropRatio / (1 - threshold));
        
        // 이전 처리량이 높을수록 신뢰도 증가
        double absoluteConfidence = Math.min(1.0, previousThroughput / 10.0); // 10 req/s 기준
        
        // 두 신뢰도의 평균
        double confidence = (ratioConfidence + absoluteConfidence) / 2.0;
        
        return Math.max(0.0, Math.min(1.0, confidence));
    }
}