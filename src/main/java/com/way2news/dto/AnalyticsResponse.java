package com.way2news.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers shown on the admin dashboard. */
public class AnalyticsResponse {

    private long totalUsers;
    private long totalArticles;
    private long totalCategories;
    private long totalReads;
    private Map<String, Long> articlesByCategory = new LinkedHashMap<>();
    private Map<String, Long> readsByCategory = new LinkedHashMap<>();
    private List<TopArticle> topArticles;

    public static class TopArticle {
        private final String id;
        private final String title;
        private final String category;
        private final long reads;

        public TopArticle(String id, String title, String category, long reads) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.reads = reads;
        }

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getCategory() { return category; }
        public long getReads() { return reads; }
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalArticles() { return totalArticles; }
    public void setTotalArticles(long totalArticles) { this.totalArticles = totalArticles; }
    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }
    public long getTotalReads() { return totalReads; }
    public void setTotalReads(long totalReads) { this.totalReads = totalReads; }
    public Map<String, Long> getArticlesByCategory() { return articlesByCategory; }
    public void setArticlesByCategory(Map<String, Long> articlesByCategory) { this.articlesByCategory = articlesByCategory; }
    public Map<String, Long> getReadsByCategory() { return readsByCategory; }
    public void setReadsByCategory(Map<String, Long> readsByCategory) { this.readsByCategory = readsByCategory; }
    public List<TopArticle> getTopArticles() { return topArticles; }
    public void setTopArticles(List<TopArticle> topArticles) { this.topArticles = topArticles; }
}
