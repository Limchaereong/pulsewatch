package com.pulsewatch.alert.sender.slack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Slack 메시지 모델
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlackMessage {
    
    private String text;
    private String username;
    
    @JsonProperty("icon_emoji")
    private String iconEmoji;
    
    @JsonProperty("icon_url")
    private String iconUrl;
    
    private String channel;
    
    private List<SlackAttachment> attachments;
}