package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.core.model.BaselineState;
import com.pulsewatch.core.model.DetectedPattern;
import com.pulsewatch.core.model.WindowState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 단계 6: Pattern Detection Orchestrator
 * 
 * 모든 Pattern Detector를 실행하여 패턴 감지
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PatternDetectionOrchestrator {
    
    private final List<PatternDetector> detectors;
    private final StateManager stateManager;
    
    /**
     * 모든 패턴 감지 실행
     */
    public List<DetectedPattern> detectAll(String partitionKey, WindowState current) {
        List<DetectedPattern> detectedPatterns = new ArrayList<>();
        
        // 이전 Window State 조회
        WindowState previous = stateManager.getPreviousWindowState(partitionKey, current.getWindow());
        
        // Baseline State 조회
        BaselineState baseline = stateManager.getBaseline(partitionKey);
        
        // 각 Detector 실행
        for (PatternDetector detector : detectors) {
            try {
                DetectedPattern pattern = detector.detect(current, previous, baseline);
                
                if (pattern != null) {
                    // 추가 메타데이터 설정
                    pattern.setPartitionKey(partitionKey);
                    pattern.setWindow(current.getWindow());
                    
                    detectedPatterns.add(pattern);
                    
                    log.info("Pattern detected: type={}, confidence={:.2f}, partitionKey={}", 
                        pattern.getPatternType(), pattern.getConfidence(), partitionKey);
                }
                
            } catch (Exception e) {
                log.error("Error in pattern detector {}: {}", 
                    detector.getClass().getSimpleName(), e.getMessage(), e);
            }
        }
        
        log.debug("Pattern detection completed: partitionKey={}, patterns={}", 
            partitionKey, detectedPatterns.size());
        
        return detectedPatterns;
    }
    
    /**
     * 특정 패턴 타입만 감지
     */
    public List<DetectedPattern> detectSpecific(String partitionKey, WindowState current, 
                                               Class<? extends PatternDetector> detectorClass) {
        List<DetectedPattern> detectedPatterns = new ArrayList<>();
        
        WindowState previous = stateManager.getPreviousWindowState(partitionKey, current.getWindow());
        BaselineState baseline = stateManager.getBaseline(partitionKey);
        
        for (PatternDetector detector : detectors) {
            if (detector.getClass().equals(detectorClass)) {
                try {
                    DetectedPattern pattern = detector.detect(current, previous, baseline);
                    
                    if (pattern != null) {
                        pattern.setPartitionKey(partitionKey);
                        pattern.setWindow(current.getWindow());
                        detectedPatterns.add(pattern);
                    }
                    
                } catch (Exception e) {
                    log.error("Error in specific pattern detector {}: {}", 
                        detector.getClass().getSimpleName(), e.getMessage(), e);
                }
                break;
            }
        }
        
        return detectedPatterns;
    }
}