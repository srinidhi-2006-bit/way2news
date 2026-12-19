package com.way2news.repository;

import com.way2news.model.Bookmark;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends MongoRepository<Bookmark, String> {
    List<Bookmark> findByUserIdOrderBySavedAtDesc(String userId);
    Optional<Bookmark> findByUserIdAndArticleId(String userId, String articleId);
    boolean existsByUserIdAndArticleId(String userId, String articleId);
    void deleteByUserIdAndArticleId(String userId, String articleId);
    void deleteByArticleId(String articleId);
}
