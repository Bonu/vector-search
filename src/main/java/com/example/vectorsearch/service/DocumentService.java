package com.example.vectorsearch.service;

import com.example.vectorsearch.dto.DocumentCreateRequest;
import com.example.vectorsearch.dto.DocumentResponse;
import com.example.vectorsearch.dto.SearchRequest;
import com.example.vectorsearch.dto.SearchResponse;
import com.example.vectorsearch.model.Document;
import com.example.vectorsearch.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;
    private final VectorDatabaseService vectorDatabaseService;
    private final DocumentChunkingService chunkingService;
    
    public DocumentService(DocumentRepository documentRepository,
                          EmbeddingService embeddingService,
                          VectorDatabaseService vectorDatabaseService,
                          DocumentChunkingService chunkingService) {
        this.documentRepository = documentRepository;
        this.embeddingService = embeddingService;
        this.vectorDatabaseService = vectorDatabaseService;
        this.chunkingService = chunkingService;
    }
    
    public DocumentResponse addDocument(DocumentCreateRequest request) {
        try {
            // Create document entity
            Document document = new Document(request.getTitle(), request.getContent());
            document.setMetadata(request.getMetadata());
            
            // Save to database first
            document = documentRepository.save(document);
            
            // Generate embedding
            String fullText = document.getFullText();
            List<Float> embedding = embeddingService.generateEmbedding(fullText);
            
            // Prepare metadata for vector database
            Map<String, Object> vectorMetadata = new HashMap<>();
            vectorMetadata.put("title", document.getTitle());
            vectorMetadata.put("content", document.getContent());
            vectorMetadata.put("created_at", document.getCreatedAt().toString());
            
            if (document.getMetadata() != null) {
                vectorMetadata.putAll(document.getMetadata());
            }
            
            // Store vector
            String vectorId = vectorDatabaseService.addVector(
                document.getId(), embedding, vectorMetadata);
            
            // Update document with vector ID
            document.setVectorId(vectorId);
            document = documentRepository.save(document);
            
            return mapToDocumentResponse(document);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to add document: " + e.getMessage(), e);
        }
    }
    
    public List<DocumentResponse> addDocumentWithChunking(DocumentCreateRequest request) {
        try {
            List<String> chunks = chunkingService.chunkText(request.getContent());
            List<DocumentResponse> responses = new ArrayList<>();
            
            for (int i = 0; i < chunks.size(); i++) {
                DocumentCreateRequest chunkRequest = new DocumentCreateRequest();
                chunkRequest.setTitle(request.getTitle() + " - Chunk " + (i + 1));
                chunkRequest.setContent(chunks.get(i));
                
                Map<String, String> chunkMetadata = new HashMap<>();
                chunkMetadata.put("parent_title", request.getTitle());
                chunkMetadata.put("chunk_index", String.valueOf(i));
                chunkMetadata.put("total_chunks", String.valueOf(chunks.size()));
                
                if (request.getMetadata() != null) {
                    chunkMetadata.putAll(request.getMetadata());
                }
                
                chunkRequest.setMetadata(chunkMetadata);
                responses.add(addDocument(chunkRequest));
            }
            
            return responses;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to add chunked document: " + e.getMessage(), e);
        }
    }
    
    public SearchResponse search(SearchRequest request) {
        try {
            // Generate query embedding
            List<Float> queryEmbedding = embeddingService.generateEmbedding(request.getQuery());
            
            // Perform vector search
            List<VectorDatabaseService.SearchResult> vectorResults = 
                vectorDatabaseService.searchSimilar(
                    queryEmbedding, 
                    request.getTopK(), 
                    request.getScoreThreshold()
                );
            
            // Enrich with document data
            List<SearchResponse.SearchResult> results = vectorResults.stream()
                .map(this::mapToSearchResult)
                .collect(Collectors.toList());
            
            // Optional: Hybrid search with keyword matching
            if (request.isIncludeKeywordSearch()) {
                results = performHybridSearch(request.getQuery(), results, request.getTopK());
            }
            
            SearchResponse response = new SearchResponse();
            response.setQuery(request.getQuery());
            response.setResults(results);
            response.setTotalResults(results.size());
            response.setProcessingTimeMs(System.currentTimeMillis());
            
            return response;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to search documents: " + e.getMessage(), e);
        }
    }
    
    private List<SearchResponse.SearchResult> performHybridSearch(
            String query, List<SearchResponse.SearchResult> vectorResults, int topK) {
        
        Set<String> queryWords = Arrays.stream(query.toLowerCase().split("\\s+"))
            .collect(Collectors.toSet());
        
        return vectorResults.stream()
            .map(result -> {
                // Calculate keyword score
                String content = (result.getTitle() + " " + result.getContent()).toLowerCase();
                Set<String> contentWords = Arrays.stream(content.split("\\s+"))
                    .collect(Collectors.toSet());
                
                long matchingWords = queryWords.stream()
                    .mapToLong(word -> contentWords.contains(word) ? 1 : 0)
                    .sum();
                
                double keywordScore = (double) matchingWords / queryWords.size();
                
                // Combine scores (70% vector, 30% keyword)
                double hybridScore = 0.7 * result.getScore() + 0.3 * keywordScore;
                result.setScore((float) hybridScore);
                
                return result;
            })
            .sorted((a, b) -> Float.compare(b.getScore(), a.getScore()))
            .limit(topK)
            .collect(Collectors.toList());
    }
    
    public boolean deleteDocument(String documentId) {
        try {
            Optional<Document> documentOpt = documentRepository.findById(documentId);
            
            if (documentOpt.isPresent()) {
                Document document = documentOpt.get();
                
                // Delete from vector database
                if (document.getVectorId() != null) {
                    vectorDatabaseService.deleteVector(document.getVectorId());
                }
                
                // Delete from relational database
                documentRepository.delete(document);
                
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete document: " + e.getMessage(), e);
        }
    }
    
    public List<DocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream()
            .map(this::mapToDocumentResponse)
            .collect(Collectors.toList());
    }
    
    public Map<String, Object> getStats() {
        try {
            long documentCount = documentRepository.count();
            var collectionInfo = vectorDatabaseService.getCollectionInfo();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_documents", documentCount);
            stats.put("vector_count", collectionInfo.getPointsCount());
            stats.put("collection_status", collectionInfo.getStatus());
            
            return stats;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to get stats: " + e.getMessage(), e);
        }
    }
    
    private DocumentResponse mapToDocumentResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setContent(document.getContent());
        response.setVectorId(document.getVectorId());
        response.setMetadata(document.getMetadata());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        return response;
    }
    
    private SearchResponse.SearchResult mapToSearchResult(VectorDatabaseService.SearchResult vectorResult) {
        SearchResponse.SearchResult result = new SearchResponse.SearchResult();
        result.setId(vectorResult.getId());
        result.setScore(vectorResult.getScore());
        result.setTitle((String) vectorResult.getPayload().get("title"));
        result.setContent((String) vectorResult.getPayload().get("content"));
        
        // Get document metadata from database
        String documentId = (String) vectorResult.getPayload().get("document_id");
        documentRepository.findById(documentId).ifPresent(doc -> {
            result.setMetadata(doc.getMetadata());
        });
        
        return result;
    }
}
