package com.example.vectorsearch.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Profile("openai") // Use this service when 'openai' profile is active
public class OpenAIEmbeddingService implements EmbeddingService {
    
    private final WebClient webClient;
    
    @Value("${vector.embedding.api-key}")
    private String apiKey;
    
    @Value("${vector.embedding.model}")
    private String model;
    
    public OpenAIEmbeddingService(WebClient webClient) {
        this.webClient = webClient;
    }
    
    @Override
    public List<Float> generateEmbedding(String text) {
        try {
            EmbeddingRequest request = new EmbeddingRequest(text, model);
            
            EmbeddingResponse response = webClient.post()
                .uri("https://api.openai.com/v1/embeddings")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(EmbeddingResponse.class)
                .block();
            
            if (response != null && !response.data.isEmpty()) {
                return response.data.get(0).embedding;
            }
            
            throw new RuntimeException("Failed to generate embedding");
            
        } catch (Exception e) {
            throw new RuntimeException("Error generating embedding: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<List<Float>> generateEmbeddings(List<String> texts) {
        try {
            BatchEmbeddingRequest request = new BatchEmbeddingRequest(texts, model);
            
            EmbeddingResponse response = webClient.post()
                .uri("https://api.openai.com/v1/embeddings")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(EmbeddingResponse.class)
                .block();
            
            if (response != null && !response.data.isEmpty()) {
                return response.data.stream()
                    .map(data -> data.embedding)
                    .collect(Collectors.toList());
            }
            
            throw new RuntimeException("Failed to generate embeddings");
            
        } catch (Exception e) {
            throw new RuntimeException("Error generating embeddings: " + e.getMessage(), e);
        }
    }
    
    // DTO Classes
    public static class EmbeddingRequest {
        public String input;
        public String model;
        
        public EmbeddingRequest(String input, String model) {
            this.input = input;
            this.model = model;
        }
    }
    
    public static class BatchEmbeddingRequest {
        public List<String> input;
        public String model;
        
        public BatchEmbeddingRequest(List<String> input, String model) {
            this.input = input;
            this.model = model;
        }
    }
    
    public static class EmbeddingResponse {
        public List<EmbeddingData> data;
        
        public static class EmbeddingData {
            public List<Float> embedding;
        }
    }
}
