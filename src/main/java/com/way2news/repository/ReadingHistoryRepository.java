package com.way2news.repository;

import com.way2news.model.ReadingHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReadingHistoryRepository extends MongoRepository<ReadingHistory, String> {
    List<ReadingHistory> findByUserId(String userId);
    List<ReadingHistory> findByUserIdOrderByReadAtDesc(String userId);
    Optional<ReadingHistory> findFirstByUserIdAndArticleIdOrderByReadAtDesc(String userId, String articleId);
    long countByCategory(String category);
    void deleteByArticleId(String articleId);
}
