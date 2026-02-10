package com.pulsewatch.alert.config;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Kubernetes Client 설정
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "alert.auto-action.enabled", havingValue = "true")
public class KubernetesConfig {
    
    @Value("${alert.auto-action.kubernetes.config-path:}")
    private String configPath;
    
    @Bean
    public KubernetesClient kubernetesClient() {
        try {
            KubernetesClientBuilder builder = new KubernetesClientBuilder();
            
            // 설정 파일 경로가 지정되어 있으면 사용
            if (configPath != null && !configPath.trim().isEmpty()) {
                // 파일 기반 설정은 향후 구현
                log.info("Using default Kubernetes client configuration");
            }
            
            KubernetesClient client = builder.build();
            
            // 연결 테스트
            String version = client.getKubernetesVersion().getGitVersion();
            log.info("Connected to Kubernetes cluster: version={}", version);
            
            return client;
            
        } catch (Exception e) {
            log.error("Failed to create Kubernetes client: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Kubernetes client", e);
        }
    }
}