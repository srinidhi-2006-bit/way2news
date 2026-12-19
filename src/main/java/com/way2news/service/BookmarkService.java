package com.way2news.service;

import com.way2news.dto.ArticleResponse;
import com.way2news.exception.ApiException;
import com.way2news.model.Article;
import com.way2news.model.Bookmark;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.BookmarkRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final ArticleRepository articleRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository, ArticleRepository articleRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.articleRepository = articleRepository;
    }

    public Map<String, Object> toggle(String userId, String articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Article not found"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("articleId", article.getId());
        if (bookmarkRepository.existsByUserIdAndArticleId(userId, article.getId())) {
            bookmarkRepository.deleteByUserIdAndArticleId(userId, article.getId());
            result.put("bookmarked", false);
        } else {
            Bookmark b = new Bookmark();
            b.setUserId(userId);
            b.setArticleId(article.getId());
            b.setSavedAt(Instant.now());
            bookmarkRepository.save(b);
            result.put("bookmarked", true);
        }
        return result;
    }

    public void remove(String userId, String articleId) {
        bookmarkRepository.deleteByUserIdAndArticleId(userId, articleId);
    }

    public List<String> savedIds(String userId) {
        List<String> ids = new ArrayList<>();
        for (Bookmark b : bookmarkRepository.findByUserIdOrderBySavedAtDesc(userId)) {
            ids.add(b.getArticleId());
        }
        return ids;
    }

    public List<ArticleResponse> listSaved(String userId) {
        List<Bookmark> bookmarks = bookmarkRepository.findByUserIdOrderBySavedAtDesc(userId);
        List<String> ids = new ArrayList<>();
        for (Bookmark b : bookmarks) {
            ids.add(b.getArticleId());
        }
        Map<String, Article> articles = new HashMap<>();
        for (Article a : articleRepository.findAllById(ids)) {
            articles.put(a.getId(), a);
        }
        List<ArticleResponse> result = new ArrayList<>();
        for (Bookmark b : bookmarks) {
            Article a = articles.get(b.getArticleId());
            if (a != null) {
                result.add(ArticleMapper.toResponse(a));
            }
        }
        return result;
    }
}
