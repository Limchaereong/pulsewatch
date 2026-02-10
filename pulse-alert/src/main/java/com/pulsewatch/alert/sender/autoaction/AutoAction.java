package com.pulsewatch.alert.sender.autoaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 자동 액션 모델
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoAction {
    
    private ActionType type;
    private String targetService;
    private double scaleMultiplier;
    private int maxReplicas;
    private int minReplicas;
    
    // 추가 파라미터
    private String reason;
    private String description;
}