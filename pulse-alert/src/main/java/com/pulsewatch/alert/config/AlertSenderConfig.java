package com.pulsewatch.alert.config;

import com.pulsewatch.alert.sender.AlertChannel;
import com.pulsewatch.alert.sender.AlertSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Alert Sender 설정
 */
@Slf4j
@Configuration
public class AlertSenderConfig {
    
    /**
     * AlertSender들을 AlertChannel별로 매핑
     */
    @Bean
    public Map<AlertChannel, AlertSender> alertSenders(List<AlertSender> senders) {
        Map<AlertChannel, AlertSender> senderMap = senders.stream()
            .filter(AlertSender::isEnabled)
            .collect(Collectors.toMap(
                AlertSender::getChannel,
                Function.identity()
            ));
        
        log.info("Configured alert senders: {}", senderMap.keySet());
        
        return senderMap;
    }
}