package com.example.vectorsearch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class EmbeddingServiceFactory {
    
    @Value("${vector.embedding.provider:local}")
    private String provider;
    
    @Bean
    @Primary
    public EmbeddingService createEmbeddingService(
            LocalEmbeddingService localEmbeddingService) {
        
        return switch (provider.toLowerCase()) {
            case "local", "sentence-transformers" -> localEmbeddingService;
            case "openai" -> {
                System.out.println("OpenAI provider requested but not available in local profile");
                yield localEmbeddingService;
            }
            default -> {
                System.out.println("Unknown embedding provider: " + provider + ", defaulting to local");
                yield localEmbeddingService;
            }
        };
    }
}
