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
 * Error Spike Detector
 * 
 * 에러율 급증 패턴 감지
 */
@Slf4j
@Component
public class ErrorSpikeDetector implements PatternDetector {
    
    @Value("${pulse.processing.patterns.error-spike.threshold:2.0}")
    private double threshold;
    
    @Value("${pulse.processing.patterns.error-spike.min-error-rate:0.01}")
    private double minErrorRate;
    
    @Override
    public DetectedPattern detect(WindowState current, WindowState previous, BaselineState baseline) {
        double currentErrorRate = current.getErrorRate();
        
        // 최소 요청 수 확인 (통계적 유의성)
        if (current.getTotalCount() < 10) {
            return null;
        }
        
        // 1. 절대적 에러율 확인 (baseline 없을 때)
        // 에러율이 10% 이상이면 무조건 감지
        if (currentErrorRate >= 0.10) {
            double confidence = Math.min(1.0, currentErrorRate / 0.10);
            
            return DetectedPattern.builder()
                .patternType(PatternType.ERROR_SPIKE)
                .confidence(confidence)
                .currentValue(currentErrorRate)
                .previousValue(0.0)
                .changeRatio(currentErrorRate / 0.01) // 1% 대비 비율
                .threshold(threshold)
                .detectedAt(Instant.now())
                .description(String.format("High error rate detected: %.2f%% (threshold: 10%%)", 
                    currentErrorRate * 100))
                .build();
        }
        
        // 2. 최소 에러율 확인 (상대적 비교용)
        if (currentErrorRate <= minErrorRate) {
            return null;
        }
        
        // 3. 이전 Window와 비교
        if (previous != null && previous.getTotalCount() > 0) {
            double previousErrorRate = previous.getErrorRate();
            double changeRatio = currentErrorRate / (previousErrorRate + 0.0001); // 0으로 나누기 방지
            
            if (changeRatio >= threshold) {
                double confidence = calculateConfidence(changeRatio, threshold);
                
                return DetectedPattern.builder()
                    .patternType(PatternType.ERROR_SPIKE)
                    .confidence(confidence)
                    .currentValue(currentErrorRate)
                    .previousValue(previousErrorRate)
                    .changeRatio(changeRatio)
                    .threshold(threshold)
                    .detectedAt(Instant.now())
                    .description(String.format("Error rate spiked from %.2f%% to %.2f%% (%.1fx increase)", 
                        previousErrorRate * 100, currentErrorRate * 100, changeRatio))
                    .build();
            }
        }
        
        return null;
    }
    
    /**
     * 신뢰도 계산
     */
    private double calculateConfidence(double changeRatio, double threshold) {
        // 변화율이 클수록 신뢰도 높음
        double confidence = Math.min(1.0, (changeRatio - threshold) / threshold + 0.5);
        return Math.max(0.0, confidence);
    }
}