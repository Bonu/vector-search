package com.example.vectorsearch.controller;

import com.example.vectorsearch.dto.*;
import com.example.vectorsearch.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Vector Search", description = "Vector database search operations")
@CrossOrigin(origins = "*")
public class DocumentController {
    
    private final DocumentService documentService;
    
    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }
    
    @PostMapping("/documents")
    @Operation(summary = "Add a new document")
    public ResponseEntity<DocumentResponse> addDocument(@Valid @RequestBody DocumentCreateRequest request) {
        try {
            DocumentResponse response = documentService.addDocument(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/documents/chunked")
    @Operation(summary = "Add a document with automatic chunking")
    public ResponseEntity<List<DocumentResponse>> addDocumentWithChunking(
            @Valid @RequestBody DocumentCreateRequest request) {
        try {
            List<DocumentResponse> responses = documentService.addDocumentWithChunking(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(responses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/search")
    @Operation(summary = "Search documents by semantic similarity")
    public ResponseEntity<SearchResponse> searchDocuments(@Valid @RequestBody SearchRequest request) {
        try {
            long startTime = System.currentTimeMillis();
            SearchResponse response = documentService.search(request);
            response.setProcessingTimeMs(System.currentTimeMillis() - startTime);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/documents")
    @Operation(summary = "Get all documents")
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        try {
            List<DocumentResponse> documents = documentService.getAllDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/documents/{id}")
    @Operation(summary = "Delete a document")
    public ResponseEntity<Void> deleteDocument(@PathVariable String id) {
        try {
            boolean deleted = documentService.deleteDocument(id);
            if (deleted) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/upload")
    @Operation(summary = "Upload and process a text file")
    public ResponseEntity<List<DocumentResponse>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "enableChunking", defaultValue = "true") boolean enableChunking) {
        
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            String content = new String(file.getBytes());
            String filename = file.getOriginalFilename();
            
            DocumentCreateRequest request = new DocumentCreateRequest();
            request.setTitle(filename != null ? filename : "Uploaded Document");
            request.setContent(content);
            request.setEnableChunking(enableChunking);
            
            List<DocumentResponse> responses;
            if (enableChunking) {
                responses = documentService.addDocumentWithChunking(request);
            } else {
                responses = List.of(documentService.addDocument(request));
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(responses);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/stats")
    @Operation(summary = "Get collection statistics")
    public ResponseEntity<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = documentService.getStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
