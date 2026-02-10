package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.core.model.BaselineState;
import com.pulsewatch.core.model.DetectedPattern;
import com.pulsewatch.core.model.WindowState;

/**
 * Pattern Detector 인터페이스
 */
public interface PatternDetector {
    
    /**
     * 패턴 감지
     * 
     * @param current 현재 Window State
     * @param previous 이전 Window State
     * @param baseline Baseline State
     * @return 감지된 패턴 (없으면 null)
     */
    DetectedPattern detect(WindowState current, WindowState previous, BaselineState baseline);
}