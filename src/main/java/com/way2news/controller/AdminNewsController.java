package com.way2news.controller;

import com.way2news.dto.AnalyticsResponse;
import com.way2news.dto.ArticleRequest;
import com.way2news.dto.ArticleResponse;
import com.way2news.dto.PageResponse;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.AnalyticsService;
import com.way2news.service.ExternalNewsService;
import com.way2news.service.NewsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin panel APIs (SecurityConfig restricts /api/admin/** to ROLE_ADMIN):
 * POST/PUT/DELETE/GET /api/admin/news and GET /api/admin/analytics
 */
@RestController
@RequestMapping("/api/admin")
public class AdminNewsController {

    private final NewsService newsService;
    private final AnalyticsService analyticsService;
    private final ExternalNewsService externalNewsService;

    public AdminNewsController(NewsService newsService,
                               AnalyticsService analyticsService,
                               ExternalNewsService externalNewsService) {
        this.newsService = newsService;
        this.analyticsService = analyticsService;
        this.externalNewsService = externalNewsService;
    }

    @GetMapping("/news")
    public PageResponse<ArticleResponse> list(@RequestParam(name = "category", required = false) String category,
                                              @RequestParam(name = "q", required = false) String q,
                                              @RequestParam(name = "page", defaultValue = "0") int page,
                                              @RequestParam(name = "size", defaultValue = "10") int size) {
        return newsService.list(category, q, page, size);
    }

    @PostMapping("/news")
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        AppPrincipal admin = CurrentUser.require();
        return ResponseEntity.status(HttpStatus.CREATED).body(newsService.create(request, admin.getId()));
    }

    @PutMapping("/news/{id}")
    public ArticleResponse update(@PathVariable("id") String id, @Valid @RequestBody ArticleRequest request) {
        AppPrincipal admin = CurrentUser.require();
        return newsService.update(id, request, admin.getId());
    }

    @DeleteMapping("/news/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        CurrentUser.require();
        newsService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics() {
        externalNewsService.syncOnUserAction("admin-analytics");
        return analyticsService.summary();
    }
}
