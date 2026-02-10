package com.pulsewatch.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import java.time.Duration;

/**
 * Elasticsearch Configuration
 */
@Configuration
@EnableElasticsearchRepositories(basePackages = "com.pulsewatch.api.repository")
public class ElasticsearchConfig extends ElasticsearchConfiguration {
    
    @Value("${spring.elasticsearch.uris}")
    private String elasticsearchUri;
    
    @Value("${spring.elasticsearch.connection-timeout:5s}")
    private Duration connectionTimeout;
    
    @Value("${spring.elasticsearch.socket-timeout:60s}")
    private Duration socketTimeout;
    
    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
            .connectedTo(elasticsearchUri.replace("http://", ""))
            .withConnectTimeout(connectionTimeout)
            .withSocketTimeout(socketTimeout)
            .build();
    }
}
