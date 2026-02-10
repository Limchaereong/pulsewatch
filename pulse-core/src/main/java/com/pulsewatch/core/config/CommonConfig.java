package com.pulsewatch.core.config;

import com.pulsewatch.common.event.PartitionKeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 공통 컴포넌트 설정
 */
@Configuration
public class CommonConfig {
    
    @Bean
    public PartitionKeyGenerator partitionKeyGenerator() {
        return new PartitionKeyGenerator();
    }
}