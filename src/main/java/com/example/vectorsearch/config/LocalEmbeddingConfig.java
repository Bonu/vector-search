package com.example.vectorsearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "vector.embedding.local")
public class LocalEmbeddingConfig {
    
    private String modelPath = "./models";
    private String modelName = "all-MiniLM-L6-v2";
    private int maxCacheSize = 1000;
    private boolean enableGpu = false;
    private int batchSize = 32;
    
    // Getters and setters
    public String getModelPath() { return modelPath; }
    public void setModelPath(String modelPath) { this.modelPath = modelPath; }
    
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    
    public int getMaxCacheSize() { return maxCacheSize; }
    public void setMaxCacheSize(int maxCacheSize) { this.maxCacheSize = maxCacheSize; }
    
    public boolean isEnableGpu() { return enableGpu; }
    public void setEnableGpu(boolean enableGpu) { this.enableGpu = enableGpu; }
    
    public int getBatchSize() { return batchSize; }
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
}
