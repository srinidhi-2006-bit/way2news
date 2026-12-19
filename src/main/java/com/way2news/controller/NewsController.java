package com.way2news.controller;

import com.way2news.dto.ArticleResponse;
import com.way2news.dto.PageResponse;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.ExternalNewsService;
import com.way2news.service.FeedService;
import com.way2news.service.NewsService;
import com.way2news.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;
    private final FeedService feedService;
    private final ExternalNewsService externalNewsService;
    private final UserService userService;

    public NewsController(NewsService newsService,
                          FeedService feedService,
                          ExternalNewsService externalNewsService,
                          UserService userService) {
        this.newsService = newsService;
        this.feedService = feedService;
        this.externalNewsService = externalNewsService;
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<ArticleResponse> list(@RequestParam(name = "category", required = false) String category,
                                              @RequestParam(name = "q", required = false) String q,
                                              @RequestParam(name = "area", required = false) String area,
                                              @RequestParam(name = "lang", required = false) String lang,
                                              @RequestParam(name = "page", defaultValue = "0") int page,
                                              @RequestParam(name = "size", defaultValue = "10") int size) {
        String effectiveArea = (area != null && !area.isBlank()) ? area.trim() : null;
        String effectiveLang = (lang != null && !lang.isBlank()) ? UserService.normalizeLanguage(lang) : null;
        AppPrincipal principal = CurrentUser.get();
        if (principal != null && !principal.isAdmin()) {
            if (effectiveArea == null) {
                effectiveArea = userService.getLocalArea(principal.getId());
            }
            if (effectiveLang == null) {
                effectiveLang = userService.getPreferredLanguage(principal.getId());
            }
        }
        if (effectiveLang == null) {
            effectiveLang = "English";
        }
        if (page == 0) {
            if ("local".equalsIgnoreCase(category) && effectiveArea != null) {
                externalNewsService.syncLocalArea(effectiveArea, effectiveLang);
            }
            externalNewsService.syncLanguage(effectiveLang);
        }
        return newsService.list(category, q, effectiveArea, effectiveLang, page, size);
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable("id") String id) {
        return newsService.get(id);
    }

    @GetMapping("/feed/{userId}")
    public List<ArticleResponse> feed(@PathVariable("userId") String userId,
                                      @RequestParam(name = "lang", required = false) String lang,
                                      @RequestParam(name = "limit", defaultValue = "20") int limit) {
        CurrentUser.requireSelfOrAdmin(userId);
        String area = userService.getLocalArea(userId);
        String effectiveLang = (lang != null && !lang.isBlank())
                ? UserService.normalizeLanguage(lang)
                : userService.getPreferredLanguage(userId);
        if (area != null) {
            externalNewsService.syncLocalArea(area, effectiveLang);
        }
        externalNewsService.syncLanguage(effectiveLang);
        return feedService.feed(userId, effectiveLang, limit);
    }
}
