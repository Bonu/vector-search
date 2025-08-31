package com.example.vectorsearch.repository;

import com.example.vectorsearch.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    
    List<Document> findByTitleContainingIgnoreCase(String title);
    
    List<Document> findByContentContainingIgnoreCase(String content);
    
    @Query("SELECT d FROM Document d WHERE d.vectorId = :vectorId")
    Optional<Document> findByVectorId(@Param("vectorId") String vectorId);
    
    @Query("SELECT d FROM Document d WHERE " +
           "LOWER(d.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Document> findByKeyword(@Param("keyword") String keyword);
}
