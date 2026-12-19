package com.way2news.service;

import com.way2news.dto.HistoryRequest;
import com.way2news.dto.HistoryResponse;
import com.way2news.exception.ApiException;
import com.way2news.model.Article;
import com.way2news.model.ReadingHistory;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.ReadingHistoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class HistoryService {

    private static final int MAX_ITEMS = 200;
    private static final long DUPLICATE_WINDOW_SECONDS = 60;

    private final ReadingHistoryRepository historyRepository;
    private final ArticleRepository articleRepository;

    public HistoryService(ReadingHistoryRepository historyRepository, ArticleRepository articleRepository) {
        this.historyRepository = historyRepository;
        this.articleRepository = articleRepository;
    }

    /** Records that a user opened an article. The category is copied so personalization can count reads quickly. */
    public HistoryResponse log(String userId, HistoryRequest request) {
        Article article = articleRepository.findById(request.getArticleId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Article not found"));

        double score = request.getEngagementScore() == null ? 1.0 : request.getEngagementScore();
        score = Math.max(0.0, Math.min(score, 10.0));

        // The same article opened twice within a minute (e.g. card popup, then full page) is one reading event.
        Instant now = Instant.now();
        ReadingHistory previous = historyRepository
                .findFirstByUserIdAndArticleIdOrderByReadAtDesc(userId, article.getId()).orElse(null);
        if (previous != null && previous.getReadAt() != null
                && Duration.between(previous.getReadAt(), now).getSeconds() < DUPLICATE_WINDOW_SECONDS) {
            previous.setReadAt(now);
            previous.setEngagementScore(Math.max(previous.getEngagementScore(), score));
            return toResponse(historyRepository.save(previous), article);
        }

        ReadingHistory entry = new ReadingHistory();
        entry.setUserId(userId);
        entry.setArticleId(article.getId());
        entry.setCategory(article.getCategory());
        entry.setReadAt(now);
        entry.setEngagementScore(score);
        entry = historyRepository.save(entry);
        return toResponse(entry, article);
    }

    /** Newest first, at most 200 entries. */
    public List<HistoryResponse> list(String userId) {
        List<ReadingHistory> entries = historyRepository.findByUserIdOrderByReadAtDesc(userId);
        if (entries.size() > MAX_ITEMS) {
            entries = entries.subList(0, MAX_ITEMS);
        }
        Set<String> ids = new HashSet<>();
        for (ReadingHistory h : entries) {
            ids.add(h.getArticleId());
        }
        Map<String, Article> articles = new HashMap<>();
        for (Article a : articleRepository.findAllById(ids)) {
            articles.put(a.getId(), a);
        }
        List<HistoryResponse> result = new ArrayList<>();
        for (ReadingHistory h : entries) {
            result.add(toResponse(h, articles.get(h.getArticleId())));
        }
        return result;
    }

    private HistoryResponse toResponse(ReadingHistory h, Article article) {
        HistoryResponse r = new HistoryResponse();
        r.setId(h.getId());
        r.setArticleId(h.getArticleId());
        r.setTitle(article == null ? "(article removed)" : article.getTitle());
        r.setCategory(h.getCategory());
        r.setReadAt(h.getReadAt());
        r.setEngagementScore(h.getEngagementScore());
        return r;
    }
}
