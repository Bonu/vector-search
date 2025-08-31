package com.example.vectorsearch.config;

import io.qdrant.client.QdrantGrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class VectorDatabaseConfig {
    
    @Value("${vector.database.url}")
    private String qdrantUrl;
    
    @Bean
    public QdrantGrpcClient qdrantClient() {
        String host = qdrantUrl.replace("http://", "").replace("https://", "");
        // Remove port if present in URL
        if (host.contains(":")) {
            host = host.split(":")[0];
        }
        return QdrantGrpcClient.newBuilder(
            host,
            6334, // gRPC port
            false  // TLS
        ).build();
    }
    
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
            .build();
    }
}
