package com.pulsewatch.producer.filter;

import com.pulsewatch.common.event.PulseEvent;
import com.pulsewatch.producer.buffer.LocalEventBuffer;
import com.pulsewatch.producer.normalizer.EventNormalizer;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Pulse Event Filter
 * 
 * 모든 HTTP 요청/응답을 캡처하여 PulseEvent로 변환 후 버퍼에 저장
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class PulseEventFilter implements Filter {
    
    private final EventNormalizer normalizer;
    private final LocalEventBuffer buffer;
    
    @Override
    public void doFilter(ServletRequest request, 
                        ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        if (!(request instanceof HttpServletRequest) || 
            !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 요청 시작 시간 기록
        long startTime = System.currentTimeMillis();
        
        try {
            // 요청 처리
            chain.doFilter(request, response);
        } finally {
            // 응답 시간 계산
            long latency = System.currentTimeMillis() - startTime;
            
            // PulseEvent 생성 및 버퍼에 추가
            try {
                PulseEvent event = normalizer.normalize(httpRequest, httpResponse, latency);
                
                boolean success = buffer.offer(event);
                
                if (!success) {
                    log.warn("Failed to add event to buffer: {}", event.getEventId());
                }
            } catch (Exception e) {
                log.error("Failed to process event", e);
            }
        }
    }
}
