package com.way2news.repository;

import com.way2news.model.Article;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ArticleRepository extends MongoRepository<Article, String> {
    long countByCategory(String category);
    boolean existsBySourceUrl(String sourceUrl);
}
