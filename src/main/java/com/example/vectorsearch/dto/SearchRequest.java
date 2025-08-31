package com.example.vectorsearch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public class SearchRequest {
    
    @NotBlank(message = "Query is required")
    private String query;
    
    @Min(value = 1, message = "topK must be at least 1")
    @Max(value = 100, message = "topK must be at most 100")
    private int topK = 5;
    
    @Min(value = 0, message = "Score threshold must be between 0 and 1")
    @Max(value = 1, message = "Score threshold must be between 0 and 1")
    private double scoreThreshold = 0.5;
    
    private boolean includeKeywordSearch = false;
    
    private Map<String, String> filters;
    
    // Getters and setters
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    
    public int getTopK() { return topK; }
    public void setTopK(int topK) { this.topK = topK; }
    
    public double getScoreThreshold() { return scoreThreshold; }
    public void setScoreThreshold(double scoreThreshold) { this.scoreThreshold = scoreThreshold; }
    
    public boolean isIncludeKeywordSearch() { return includeKeywordSearch; }
    public void setIncludeKeywordSearch(boolean includeKeywordSearch) { 
        this.includeKeywordSearch = includeKeywordSearch; 
    }
    
    public Map<String, String> getFilters() { return filters; }
    public void setFilters(Map<String, String> filters) { this.filters = filters; }
}
