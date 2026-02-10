package com.pulsewatch.alert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * PulseWatch Alert Channel Application
 */
@SpringBootApplication
@EnableAsync
public class PulseAlertApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PulseAlertApplication.class, args);
    }
}