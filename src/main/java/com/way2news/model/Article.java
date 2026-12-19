package com.way2news.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Collection: articles (short-form news items published by the admin) */
@Document(collection = "articles")
public class Article {

    @Id
    private String id;
    private String title;
    /** Short-form summary shown on the news card (max ~60 words) */
    private String summary;
    /** Full story shown when the reader clicks "Read more" (paragraphs separated by a blank line). Optional. */
    private String content;
    @Indexed
    private String category;
    @Indexed
    private String localArea;
    @Indexed
    private String language = "English";
    private String source;
    /** Optional image; cards fall back to a coloured banner when empty */
    private String imageUrl;
    @Indexed
    private Instant publishedAt = Instant.now();
    /** Link to the original story (set for articles imported from a news API) */
    @Indexed
    private String sourceUrl;
    /** id of the admin who published / last edited the article */
    private String addedBy;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocalArea() { return localArea; }
    public void setLocalArea(String localArea) { this.localArea = localArea; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getAddedBy() { return addedBy; }
    public void setAddedBy(String addedBy) { this.addedBy = addedBy; }
}
