package com.pulsewatch.core.processor.pipeline;

import com.pulsewatch.common.model.PatternType;
import com.pulsewatch.core.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ErrorSpikeDetector 테스트
 */
class ErrorSpikeDetectorTest {
    
    private ErrorSpikeDetector detector;
    
    @BeforeEach
    void setUp() {
        detector = new ErrorSpikeDetector();
        // 리플렉션으로 임계값 설정
        setField(detector, "threshold", 2.0);
        setField(detector, "minErrorRate", 0.01);
    }
    
    @Test
    void testDetectErrorSpike() {
        // Given
        WindowState current = createWindowState(0.05, 100); // 5% 에러율
        WindowState previous = createWindowState(0.02, 100); // 2% 에러율
        
        // When
        DetectedPattern pattern = detector.detect(current, previous, null);
        
        // Then
        assertNotNull(pattern);
        assertEquals(PatternType.ERROR_SPIKE, pattern.getPatternType());
        assertEquals(0.05, pattern.getCurrentValue(), 0.001);
        assertEquals(0.02, pattern.getPreviousValue(), 0.001);
        assertEquals(2.5, pattern.getChangeRatio(), 0.1);
        assertTrue(pattern.getConfidence() > 0.5);
    }
    
    @Test
    void testNoDetectionWhenErrorRateTooLow() {
        // Given
        WindowState current = createWindowState(0.005, 100); // 0.5% 에러율 (임계치 이하)
        WindowState previous = createWindowState(0.002, 100); // 0.2% 에러율
        
        // When
        DetectedPattern pattern = detector.detect(current, previous, null);
        
        // Then
        assertNull(pattern);
    }
    
    @Test
    void testNoDetectionWhenInsufficientRequests() {
        // Given
        WindowState current = createWindowState(0.05, 5); // 5개 요청만 (임계치 이하)
        WindowState previous = createWindowState(0.02, 5);
        
        // When
        DetectedPattern pattern = detector.detect(current, previous, null);
        
        // Then
        assertNull(pattern);
    }
    
    @Test
    void testNoDetectionWhenChangeRatioTooLow() {
        // Given
        WindowState current = createWindowState(0.03, 100); // 3% 에러율
        WindowState previous = createWindowState(0.025, 100); // 2.5% 에러율 (변화율 1.2배)
        
        // When
        DetectedPattern pattern = detector.detect(current, previous, null);
        
        // Then
        assertNull(pattern);
    }
    
    @Test
    void testDetectionWithNoPreviousWindow() {
        // Given
        WindowState current = createWindowState(0.05, 100);
        WindowState previous = null;
        
        // When
        DetectedPattern pattern = detector.detect(current, previous, null);
        
        // Then
        assertNull(pattern); // 이전 Window가 없으면 감지 안함
    }
    
    private WindowState createWindowState(double errorRate, long totalCount) {
        Window window = Window.builder()
            .type(WindowType.SLIDING)
            .start(Instant.now().minus(Duration.ofMinutes(1)))
            .end(Instant.now())
            .size(Duration.ofMinutes(1))
            .build();
        
        WindowState state = new WindowState(window);
        state.setTotalCount(totalCount);
        state.setErrorCount((long) (totalCount * errorRate));
        state.setErrorRate(errorRate);
        
        return state;
    }
    
    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}