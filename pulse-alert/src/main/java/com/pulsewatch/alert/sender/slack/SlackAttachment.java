package com.pulsewatch.alert.sender.slack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Slack 첨부 파일 모델
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlackAttachment {
    
    private String color;
    private String pretext;
    private String title;
    
    @JsonProperty("title_link")
    private String titleLink;
    
    private String text;
    private String fallback;
    
    private List<SlackField> fields;
    
    @JsonProperty("author_name")
    private String authorName;
    
    @JsonProperty("author_link")
    private String authorLink;
    
    @JsonProperty("author_icon")
    private String authorIcon;
    
    @JsonProperty("image_url")
    private String imageUrl;
    
    @JsonProperty("thumb_url")
    private String thumbUrl;
    
    private String footer;
    
    @JsonProperty("footer_icon")
    private String footerIcon;
    
    private Long ts; // timestamp
}