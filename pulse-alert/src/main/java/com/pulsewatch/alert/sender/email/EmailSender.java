package com.pulsewatch.alert.sender.email;

import com.pulsewatch.common.model.Incident;
import com.pulsewatch.common.model.Severity;
import com.pulsewatch.alert.sender.AlertChannel;
import com.pulsewatch.alert.sender.AlertSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Email 알림 전송자
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "alert.email.enabled", havingValue = "true")
public class EmailSender implements AlertSender {
    
    private final JavaMailSender mailSender;
    
    @Value("${alert.email.from}")
    private String fromEmail;
    
    @Value("#{${alert.email.recipients}}")
    private Map<String, String> recipients;
    
    @Override
    public void send(Incident incident) {
        try {
            String[] toEmails = getRecipients(incident.getSeverity());
            if (toEmails.length == 0) {
                log.warn("No email recipients configured for severity: {}", incident.getSeverity());
                return;
            }
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmails);
            helper.setSubject(buildSubject(incident));
            helper.setText(buildEmailBody(incident), true);
            
            mailSender.send(message);
            
            log.info("Email alert sent successfully: incidentId={}, recipients={}", 
                incident.getIncidentId(), String.join(",", toEmails));
                
        } catch (Exception e) {
            log.error("Failed to send email alert: incidentId={}, error={}", 
                incident.getIncidentId(), e.getMessage(), e);
        }
    }
    
    @Override
    public AlertChannel getChannel() {
        return AlertChannel.EMAIL;
    }
    
    @Override
    public boolean isEnabled() {
        return fromEmail != null && !fromEmail.trim().isEmpty() && 
               recipients != null && !recipients.isEmpty();
    }
    
    /**
     * Severity별 수신자 조회
     */
    private String[] getRecipients(Severity severity) {
        String recipientList = recipients.get(severity.name().toLowerCase());
        if (recipientList == null || recipientList.trim().isEmpty()) {
            // 기본 수신자 (critical)
            recipientList = recipients.get("critical");
        }
        
        if (recipientList == null || recipientList.trim().isEmpty()) {
            return new String[0];
        }
        
        return recipientList.split(",");
    }
    
    /**
     * 이메일 제목 생성
     */
    private String buildSubject(Incident incident) {
        return String.format("[PulseWatch] %s %s - %s %s",
            incident.getSeverity().getEmoji(),
            incident.getSeverity().getDisplayName(),
            incident.getServiceId(),
            incident.getPatternType().getDisplayName()
        );
    }
    
    /**
     * 이메일 본문 생성
     */
    private String buildEmailBody(Incident incident) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; margin: 20px; }
                    .header { background-color: %s; color: white; padding: 15px; border-radius: 5px; }
                    .content { margin: 20px 0; }
                    .field { margin: 10px 0; }
                    .field-label { font-weight: bold; color: #333; }
                    .field-value { margin-left: 10px; }
                    .footer { margin-top: 30px; font-size: 12px; color: #666; }
                    .metrics { background-color: #f5f5f5; padding: 15px; border-radius: 5px; margin: 15px 0; }
                </style>
            </head>
            <body>
                <div class="header">
                    <h2>%s %s Incident Detected</h2>
                </div>
                
                <div class="content">
                    <div class="field">
                        <span class="field-label">Service:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">API:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">Pattern:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">Severity:</span>
                        <span class="field-value">%s %s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">Detected At:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">Incident ID:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    <div class="field">
                        <span class="field-label">Description:</span>
                        <span class="field-value">%s</span>
                    </div>
                    
                    %s
                </div>
                
                <div class="footer">
                    <p>This alert was generated by PulseWatch.</p>
                    <p>Please investigate and take appropriate action.</p>
                </div>
            </body>
            </html>
            """,
            getSeverityColor(incident.getSeverity()),
            incident.getSeverity().getEmoji(),
            incident.getPatternType().getDisplayName(),
            incident.getServiceId(),
            incident.getApiName(),
            incident.getPatternType().getDisplayName(),
            incident.getSeverity().getEmoji(),
            incident.getSeverity().getDisplayName(),
            incident.getDetectedAt().atZone(java.time.ZoneId.systemDefault()).format(formatter),
            incident.getIncidentId(),
            incident.getDescription(),
            buildMetricsSection(incident)
        );
    }
    
    /**
     * Severity별 색상 반환
     */
    private String getSeverityColor(Severity severity) {
        switch (severity) {
            case CRITICAL: return "#dc3545"; // 빨간색
            case HIGH: return "#fd7e14";     // 주황색
            case MEDIUM: return "#ffc107";   // 노란색
            case LOW: return "#28a745";      // 초록색
            default: return "#6c757d";       // 회색
        }
    }
    
    /**
     * 메트릭 섹션 생성
     */
    private String buildMetricsSection(Incident incident) {
        if (incident.getTriggerMetrics() == null || incident.getTriggerMetrics().isEmpty()) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"metrics\">");
        sb.append("<h3>Trigger Metrics</h3>");
        
        incident.getTriggerMetrics().forEach((key, value) -> {
            sb.append(String.format("<div class=\"field\">" +
                "<span class=\"field-label\">%s:</span>" +
                "<span class=\"field-value\">%s</span>" +
                "</div>", key, value));
        });
        
        sb.append("</div>");
        return sb.toString();
    }
}