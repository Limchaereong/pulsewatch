package com.example.userservice;

import com.pulsewatch.producer.config.PulseProducerAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * User Service Application
 * 
 * PulseWatch Producer가 통합된 데모 애플리케이션
 */
@SpringBootApplication(scanBasePackages = {
    "com.example.userservice",
    "com.pulsewatch.producer"
})
@Import(PulseProducerAutoConfiguration.class)
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
