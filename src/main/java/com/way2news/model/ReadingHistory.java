package com.way2news.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Collection: reading_history (one document per article opened by a user) */
@Document(collection = "reading_history")
public class ReadingHistory {

    @Id
    private String id;
    @Indexed
    private String userId;
    @Indexed
    private String articleId;
    /** Denormalised copy of the article category - makes "reads per category" cheap to compute */
    private String category;
    private Instant readAt = Instant.now();
    /** Weight of this interaction used to refine future ranking */
    private double engagementScore = 1.0;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getArticleId() { return articleId; }
    public void setArticleId(String articleId) { this.articleId = articleId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
    public double getEngagementScore() { return engagementScore; }
    public void setEngagementScore(double engagementScore) { this.engagementScore = engagementScore; }
}
