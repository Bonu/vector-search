package com.example.vectorsearch.service;

import ai.djl.Application;
import ai.djl.huggingface.translator.TextEmbeddingTranslator;
import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Profile("local") // Use this service when 'local' profile is active
public class LocalEmbeddingService implements EmbeddingService {
    
    private ZooModel<String, float[]> model;
    private final ConcurrentHashMap<String, List<Float>> embeddingCache = new ConcurrentHashMap<>();
    
    @Value("${vector.embedding.model:sentence-transformers/all-MiniLM-L6-v2}")
    private String modelName;
    
    @Value("${vector.embedding.cache-dir:./models}")
    private String cacheDir;
    
    @PostConstruct
    public void initializeModel() {
        try {
            System.out.println("Initializing local embedding model: " + modelName);
            System.out.println("Model cache directory: " + cacheDir);
            
            // Create criteria for model loading
            Criteria<String, float[]> criteria = Criteria.builder()
                .optApplication(Application.NLP.TEXT_EMBEDDING)
                .setTypes(String.class, float[].class)
                .optModelUrls("djl://ai.djl.huggingface.pytorch/sentence-transformers/all-MiniLM-L6-v2")
                .optEngine("PyTorch")
                .optProgress(new ProgressBar())
                .build();
            
            // Load the model (will download if not cached)
            this.model = criteria.loadModel();
            
            System.out.println("Model loaded successfully!");
            System.out.println("Vector dimension: " + getVectorDimension());
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to load embedding model: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Float> generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }
        
        // Check cache first
        String cacheKey = text.trim().toLowerCase();
        if (embeddingCache.containsKey(cacheKey)) {
            return embeddingCache.get(cacheKey);
        }
        
        try (Predictor<String, float[]> predictor = model.newPredictor()) {
            float[] embedding = predictor.predict(text.trim());
            List<Float> embeddingList = new ArrayList<>();
            for (float f : embedding) {
                embeddingList.add(f);
            }
            
            // Cache the result
            embeddingCache.put(cacheKey, embeddingList);
            
            return embeddingList;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate embedding: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<List<Float>> generateEmbeddings(List<String> texts) {
        List<List<Float>> result = new ArrayList<>();
        for (String text : texts) {
            result.add(generateEmbedding(text));
        }
        return result;
    }
    
    public int getVectorDimension() {
        try (Predictor<String, float[]> predictor = model.newPredictor()) {
            float[] testEmbedding = predictor.predict("test");
            return testEmbedding.length;
        } catch (Exception e) {
            return 384; // Default dimension for all-MiniLM-L6-v2
        }
    }
    
    @PreDestroy
    public void cleanup() {
        if (model != null) {
            model.close();
            System.out.println("Embedding model closed");
        }
    }
}
