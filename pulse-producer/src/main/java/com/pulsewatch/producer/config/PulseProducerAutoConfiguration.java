package com.pulsewatch.producer.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * PulseWatch Producer Auto Configuration
 * 
 * pulse-producer를 다른 애플리케이션에 통합할 때 자동으로 설정되도록 함
 */
@Configuration
@EnableAsync
@EnableScheduling
@ComponentScan(basePackages = "com.pulsewatch.producer")
public class PulseProducerAutoConfiguration {
    // 자동 설정을 위한 Configuration 클래스
}
