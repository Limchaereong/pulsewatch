package com.pulsewatch.alert.sender.slack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Slack 필드 모델
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlackField {
    
    private String title;
    private String value;
    
    @JsonProperty("short")
    private boolean shortField;
}