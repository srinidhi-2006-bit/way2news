package com.way2news.service;

import com.way2news.dto.AnalyticsResponse;
import com.way2news.model.Article;
import com.way2news.model.Category;
import com.way2news.model.ReadingHistory;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.CategoryRepository;
import com.way2news.repository.ReadingHistoryRepository;
import com.way2news.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers for the admin dashboard ("View Analytics"). */
@Service
public class AnalyticsService {

    private static final int TOP_ARTICLES = 5;

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final ReadingHistoryRepository historyRepository;

    public AnalyticsService(UserRepository userRepository,
                            ArticleRepository articleRepository,
                            CategoryRepository categoryRepository,
                            ReadingHistoryRepository historyRepository) {
        this.userRepository = userRepository;
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.historyRepository = historyRepository;
    }

    public AnalyticsResponse summary() {
        AnalyticsResponse response = new AnalyticsResponse();
        response.setTotalUsers(userRepository.count());
        response.setTotalArticles(articleRepository.count());
        response.setTotalCategories(categoryRepository.count());
        response.setTotalReads(historyRepository.count());

        Map<String, Long> articlesByCategory = new LinkedHashMap<>();
        Map<String, Long> readsByCategory = new LinkedHashMap<>();
        for (Category c : categoryRepository.findAll()) {
            articlesByCategory.put(c.getName(), articleRepository.countByCategory(c.getName()));
            readsByCategory.put(c.getName(), historyRepository.countByCategory(c.getName()));
        }
        response.setArticlesByCategory(articlesByCategory);
        response.setReadsByCategory(readsByCategory);

        // most read articles (in-memory grouping is fine at project scale)
        Map<String, Long> readsPerArticle = new HashMap<>();
        for (ReadingHistory h : historyRepository.findAll()) {
            readsPerArticle.merge(h.getArticleId(), 1L, Long::sum);
        }
        List<Map.Entry<String, Long>> entries = new ArrayList<>(readsPerArticle.entrySet());
        entries.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        List<AnalyticsResponse.TopArticle> top = new ArrayList<>();
        for (Map.Entry<String, Long> e : entries) {
            if (top.size() >= TOP_ARTICLES) {
                break;
            }
            Article article = articleRepository.findById(e.getKey()).orElse(null);
            if (article != null) {
                top.add(new AnalyticsResponse.TopArticle(article.getId(), article.getTitle(), article.getCategory(), e.getValue()));
            }
        }
        response.setTopArticles(top);
        return response;
    }
}
