package com.way2news.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Collection: bookmarks (articles saved for later by a user) */
@Document(collection = "bookmarks")
@CompoundIndex(name = "user_article_idx", def = "{'userId': 1, 'articleId': 1}", unique = true)
public class Bookmark {

    @Id
    private String id;
    @Indexed
    private String userId;
    @Indexed
    private String articleId;
    private Instant savedAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getArticleId() { return articleId; }
    public void setArticleId(String articleId) { this.articleId = articleId; }
    public Instant getSavedAt() { return savedAt; }
    public void setSavedAt(Instant savedAt) { this.savedAt = savedAt; }
}
