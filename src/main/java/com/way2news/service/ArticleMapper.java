package com.way2news.service;

import com.way2news.dto.ArticleResponse;
import com.way2news.model.Article;

/** Converts Article documents to the JSON response shape. */
public final class ArticleMapper {

    private ArticleMapper() { }

    public static ArticleResponse toResponse(Article a) {
        ArticleResponse r = new ArticleResponse();
        r.setId(a.getId());
        r.setTitle(a.getTitle());
        r.setSummary(a.getSummary());
        r.setContent(a.getContent());
        r.setCategory(a.getCategory());
        r.setLocalArea(a.getLocalArea());
        r.setLanguage(a.getLanguage());
        r.setSource(a.getSource());
        r.setImageUrl(a.getImageUrl());
        r.setPublishedAt(a.getPublishedAt());
        r.setSourceUrl(a.getSourceUrl());
        r.setAddedBy(a.getAddedBy());
        return r;
    }
}
