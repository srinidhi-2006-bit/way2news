package com.way2news.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class ArticleRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be at most 200 characters")
    private String title;

    @NotBlank(message = "Summary is required")
    @Size(max = 400, message = "Summary must be at most 400 characters (about 60 words)")
    private String summary;

    @Size(max = 6000, message = "Full story must be at most 6000 characters")
    private String content;

    @NotBlank(message = "Category is required")
    private String category;

    @Size(max = 100, message = "Source must be at most 100 characters")
    private String source;

    @Size(max = 500, message = "Image URL must be at most 500 characters")
    private String imageUrl;

    /** Optional - defaults to "now" for new articles */
    private Instant publishedAt;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
