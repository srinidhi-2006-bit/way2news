package com.way2news.dto;

import jakarta.validation.constraints.NotBlank;

public class HistoryRequest {

    @NotBlank(message = "articleId is required")
    private String articleId;

    /** Optional weight of the interaction (default 1.0, max 10) */
    private Double engagementScore;

    public String getArticleId() { return articleId; }
    public void setArticleId(String articleId) { this.articleId = articleId; }
    public Double getEngagementScore() { return engagementScore; }
    public void setEngagementScore(Double engagementScore) { this.engagementScore = engagementScore; }
}
