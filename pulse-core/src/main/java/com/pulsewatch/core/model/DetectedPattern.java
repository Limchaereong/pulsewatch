package com.pulsewatch.core.model;

import com.pulsewatch.common.model.PatternType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 감지된 패턴 정보
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetectedPattern {
    
    private PatternType patternType;
    private double confidence;
    private double currentValue;
    private double previousValue;
    private double changeRatio;
    private double threshold;
    private Instant detectedAt;
    private String description;
    
    // 추가 메타데이터
    private String partitionKey;
    private Window window;
    private Object additionalData;
}