package com.example.vectorsearch.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DocumentChunkingService {
    
    private static final int DEFAULT_CHUNK_SIZE = 500;
    private static final int DEFAULT_OVERLAP = 50;
    
    public List<String> chunkText(String text) {
        return chunkText(text, DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP);
    }
    
    public List<String> chunkText(String text, int chunkSize, int overlap) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        String[] words = text.split("\\s+");
        List<String> chunks = new ArrayList<>();
        
        for (int i = 0; i < words.length; i += chunkSize - overlap) {
            int endIndex = Math.min(i + chunkSize, words.length);
            
            if (i < words.length) {
                String chunk = String.join(" ", Arrays.copyOfRange(words, i, endIndex));
                if (!chunk.trim().isEmpty()) {
                    chunks.add(chunk.trim());
                }
            }
        }
        
        return chunks;
    }
    
    public List<String> chunkByParagraphs(String text, int maxWordsPerChunk) {
        String[] paragraphs = text.split("\\n\\s*\\n");
        List<String> chunks = new ArrayList<>();
        StringBuilder currentChunk = new StringBuilder();
        int wordCount = 0;
        
        for (String paragraph : paragraphs) {
            String[] words = paragraph.trim().split("\\s+");
            
            if (wordCount + words.length > maxWordsPerChunk && currentChunk.length() > 0) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
                wordCount = 0;
            }
            
            if (currentChunk.length() > 0) {
                currentChunk.append("\\n\\n");
            }
            currentChunk.append(paragraph);
            wordCount += words.length;
        }
        
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        return chunks;
    }
}
