package com.pulsewatch.producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * PulseWatch Producer Application
 * 
 * HTTP 요청을 자동으로 캡처하여 Kafka로 전송하는 Agent
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class PulseProducerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PulseProducerApplication.class, args);
    }
}
