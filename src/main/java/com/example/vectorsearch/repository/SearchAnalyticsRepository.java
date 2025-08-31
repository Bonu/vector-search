package com.example.vectorsearch.repository;

import com.example.vectorsearch.model.SearchAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface SearchAnalyticsRepository extends JpaRepository<SearchAnalytics, Long> {
    
    @Query("SELECT s.query as query, COUNT(s) as frequency FROM SearchAnalytics s " +
           "GROUP BY s.query ORDER BY COUNT(s) DESC LIMIT :limit")
    List<Map<String, Object>> findTopQueriesByFrequency(@Param("limit") int limit);
    
    @Query("SELECT AVG(s.processingTimeMs) FROM SearchAnalytics s")
    Double getAverageProcessingTime();
    
    @Query("SELECT s FROM SearchAnalytics s WHERE s.timestamp >= :startTime")
    List<SearchAnalytics> findRecentSearches(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT DATE(s.timestamp) as date, COUNT(s) as count FROM SearchAnalytics s " +
           "WHERE s.timestamp >= :startDate GROUP BY DATE(s.timestamp) ORDER BY DATE(s.timestamp)")
    List<Map<String, Object>> getSearchesByDate(@Param("startDate") LocalDateTime startDate);
}
