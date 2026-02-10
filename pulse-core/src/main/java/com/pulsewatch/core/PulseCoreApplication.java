package com.pulsewatch.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * PulseWatch Core Application
 * 
 * 실시간 스트림 처리 엔진
 * - Kafka Consumer로 이벤트 수신
 * - 8단계 처리 파이프라인 실행
 * - Pattern Detection 및 Incident 생성
 */
@SpringBootApplication
@EnableKafka
@EnableAsync
@EnableScheduling
public class PulseCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(PulseCoreApplication.class, args);
    }
}