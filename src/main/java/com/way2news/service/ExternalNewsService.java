package com.way2news.service;

import com.way2news.dto.ImportResult;
import com.way2news.exception.ApiException;
import com.way2news.external.NewsApiClient;
import com.way2news.model.Article;
import com.way2news.model.Category;
import com.way2news.model.User;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fetches live headlines across all categories, user local areas, and selected languages in parallel
 * so every user and admin always sees real-time news updates automatically.
 */
@Service
public class ExternalNewsService {

    private static final Logger log = LoggerFactory.getLogger(ExternalNewsService.class);

    private static final long AUTO_COOLDOWN_SECONDS = 1;
    private static final long MANUAL_COOLDOWN_SECONDS = 2;

    private final NewsApiClient client;
    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;
    private final UserRepository userRepository;
    private final String defaultLocalArea;
    private final boolean autoRefresh;
    private final AtomicBoolean refreshing = new AtomicBoolean(false);
    private final ExecutorService pool = Executors.newFixedThreadPool(12);
    private final Map<String, Instant> lastAreaSync = new ConcurrentHashMap<>();
    private final Map<String, Instant> lastLangSync = new ConcurrentHashMap<>();

    private volatile ImportResult lastResult;
    private volatile Instant lastRunAt;

    public ExternalNewsService(NewsApiClient client,
                               ArticleRepository articleRepository,
                               CategoryService categoryService,
                               UserRepository userRepository,
                               @Value("${news.api.local-query:Hyderabad}") String defaultLocalArea,
                               @Value("${news.api.auto-refresh}") boolean autoRefresh) {
        this.client = client;
        this.articleRepository = articleRepository;
        this.categoryService = categoryService;
        this.userRepository = userRepository;
        this.defaultLocalArea = defaultLocalArea;
        this.autoRefresh = autoRefresh;
    }

    public boolean isConfigured() {
        return client.isConfigured();
    }

    public boolean isAutoRefresh() {
        return autoRefresh;
    }

    public Map<String, Object> status() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("configured", client.isConfigured());
        map.put("provider", client.getProvider());
        map.put("autoRefresh", autoRefresh);
        map.put("lastResult", lastResult);
        return map;
    }

    /** Immediately fetches and stores news in the requested language across all categories. */
    public void syncLanguage(String language) {
        if (!client.isConfigured()) {
            return;
        }
        String normalizedLang = UserService.normalizeLanguage(language);
        if ("English".equalsIgnoreCase(normalizedLang)) {
            syncOnUserAction("lang:English");
            return;
        }
        String key = normalizedLang.toLowerCase();
        Instant now = Instant.now();
        Instant prev = lastLangSync.get(key);
        if (prev != null && Duration.between(prev, now).getSeconds() < AUTO_COOLDOWN_SECONDS) {
            return;
        }
        lastLangSync.put(key, now);

        List<Category> categories = categoryService.findAll();
        ImportResult res = new ImportResult(client.getProvider(), "lang:" + normalizedLang, now);
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (Category category : categories) {
            final String catName = category.getName();
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    List<NewsApiClient.RawArticle> items = client.fetch(catName, normalizedLang);
                    synchronized (res) {
                        res.addFetched(items.size());
                    }
                    String areaTag = "Local".equalsIgnoreCase(catName) ? defaultLocalArea : null;
                    for (NewsApiClient.RawArticle item : items) {
                        store(item, catName, areaTag, normalizedLang, res);
                    }
                } catch (Exception ignored) {
                }
            }, pool));
        }
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(5, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
        res.finish();
        if (res.getImported() > 0) {
            log.info("Language news sync ({}) added {} new articles", normalizedLang, res.getImported());
        }
    }

    /** Immediately fetches and stores local news for a specific user's registered local area and language. */
    public void syncLocalArea(String area, String language) {
        if (!client.isConfigured() || area == null || area.isBlank()) {
            return;
        }
        String normalizedArea = area.trim();
        String normalizedLang = UserService.normalizeLanguage(language);
        String key = (normalizedArea + ":" + normalizedLang).toLowerCase();
        Instant now = Instant.now();
        Instant prev = lastAreaSync.get(key);
        if (prev != null && Duration.between(prev, now).getSeconds() < AUTO_COOLDOWN_SECONDS) {
            return;
        }
        lastAreaSync.put(key, now);
        CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
            try {
                ImportResult res = new ImportResult(client.getProvider(), "local:" + normalizedArea + ":" + normalizedLang, now);
                List<NewsApiClient.RawArticle> items = client.fetchLocalForArea(normalizedArea, normalizedLang);
                res.addFetched(items.size());
                for (NewsApiClient.RawArticle item : items) {
                    store(item, "Local", normalizedArea, normalizedLang, res);
                }
                res.finish();
                if (res.getImported() > 0) {
                    log.info("Local area sync ({}, {}) added {} new articles", normalizedArea, normalizedLang, res.getImported());
                }
            } catch (Exception e) {
                log.debug("Local area sync ({}) skipped: {}", normalizedArea, e.getMessage());
            }
        }, pool);
        try {
            task.get(4, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
    }

    public void syncLocalArea(String area) {
        syncLocalArea(area, "English");
    }

    /** Triggers fast parallel news sync on user/admin action or page refresh, awaiting up to 4 seconds. */
    public void syncOnUserAction(String trigger) {
        if (!autoRefresh || !client.isConfigured()) {
            return;
        }
        Instant now = Instant.now();
        if (lastRunAt != null && Duration.between(lastRunAt, now).getSeconds() < AUTO_COOLDOWN_SECONDS) {
            return;
        }
        if (!refreshing.compareAndSet(false, true)) {
            return;
        }
        CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
            try {
                runImport(trigger, AUTO_COOLDOWN_SECONDS);
            } catch (Exception e) {
                log.debug("Auto news refresh ({}) skipped: {}", trigger, e.getMessage());
            } finally {
                refreshing.set(false);
            }
        }, pool);
        try {
            task.get(4, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
    }

    public void refreshInBackgroundIfStale(String trigger) {
        syncOnUserAction(trigger);
    }

    public ImportResult importLatest(String trigger) {
        if (!client.isConfigured()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "News provider is not configured.");
        }
        return runImport(trigger, MANUAL_COOLDOWN_SECONDS);
    }

    private synchronized ImportResult runImport(String trigger, long cooldownSeconds) {
        Instant now = Instant.now();
        if (lastRunAt != null && Duration.between(lastRunAt, now).getSeconds() < cooldownSeconds) {
            return lastResult;
        }
        lastRunAt = now;

        ImportResult result = new ImportResult(client.getProvider(), trigger, now);
        List<Category> categories = categoryService.findAll();
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (Category category : categories) {
            final String catName = category.getName();
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    List<NewsApiClient.RawArticle> items = client.fetch(catName, "English");
                    synchronized (result) {
                        result.addFetched(items.size());
                        if (items.isEmpty()) {
                            result.addNote(catName + ": no stories returned");
                        }
                    }
                    String areaTag = "Local".equalsIgnoreCase(catName) ? defaultLocalArea : null;
                    for (NewsApiClient.RawArticle item : items) {
                        store(item, catName, areaTag, "English", result);
                    }
                } catch (NewsApiClient.NewsApiException e) {
                    synchronized (result) {
                        result.addError(catName + ": " + e.getMessage());
                    }
                }
            }, pool));
        }

        // Also keep all registered users' custom local areas and languages updated automatically
        Set<String> userAreas = new LinkedHashSet<>();
        Set<String> userLangs = new LinkedHashSet<>();
        for (User u : userRepository.findAll()) {
            String lang = UserService.normalizeLanguage(u.getPreferredLanguage());
            if (!"English".equalsIgnoreCase(lang)) {
                userLangs.add(lang);
            }
            if (u.getLocalArea() != null && !u.getLocalArea().isBlank()) {
                userAreas.add(u.getLocalArea().trim() + "|" + lang);
            }
        }
        for (String areaLang : userAreas) {
            String[] parts = areaLang.split("\\|", 2);
            String area = parts[0];
            String lang = parts.length > 1 ? parts[1] : "English";
            if (area.equalsIgnoreCase(defaultLocalArea) && "English".equalsIgnoreCase(lang)) {
                continue;
            }
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    List<NewsApiClient.RawArticle> items = client.fetchLocalForArea(area, lang);
                    synchronized (result) {
                        result.addFetched(items.size());
                    }
                    for (NewsApiClient.RawArticle item : items) {
                        store(item, "Local", area, lang, result);
                    }
                } catch (Exception ignored) {
                }
            }, pool));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        result.finish();
        lastResult = result;
        if (result.getImported() > 0) {
            log.info("Live news sync ({}) added {} new articles in {} ms",
                    trigger, result.getImported(), Duration.between(now, result.getFinishedAt()).toMillis());
        }
        return result;
    }

    private void store(NewsApiClient.RawArticle item, String category, String localArea, String language, ImportResult result) {
        String title = NewsApiClient.clean(item.getTitle());
        String summary = NewsApiClient.clean(item.getDescription());
        String url = item.getUrl() == null ? "" : item.getUrl().trim();

        boolean removed = title != null && title.toLowerCase().contains("[removed]");
        boolean validUrl = (url.startsWith("http://") || url.startsWith("https://")) && url.length() <= 1000;
        if (title == null || summary == null || removed || !validUrl) {
            synchronized (result) { result.addSkipped(); }
            return;
        }
        if (articleRepository.existsBySourceUrl(url)) {
            synchronized (result) { result.addDuplicate(); }
            return;
        }

        Article article = new Article();
        article.setTitle(cut(title, 200));
        article.setSummary(cut(summary, 500));
        String content = NewsApiClient.clean(item.getContent());
        if (content != null && !content.equals(summary) && content.length() > 40) {
            article.setContent(cut(content, 6000));
        } else {
            article.setContent(cut(summary, 6000));
        }
        article.setCategory(category);
        article.setLanguage(UserService.normalizeLanguage(language));
        if (localArea != null && !localArea.isBlank()) {
            article.setLocalArea(localArea.trim());
        }
        article.setSource(cut(item.getSourceName() == null ? "News Desk" : item.getSourceName(), 100));
        article.setSourceUrl(url);
        String image = item.getImageUrl();
        if (image != null && (image.startsWith("http://") || image.startsWith("https://")) && image.length() <= 500) {
            article.setImageUrl(image);
        }
        article.setPublishedAt(Instant.now());
        article.setAddedBy("system:" + client.getProvider());
        articleRepository.save(article);
        synchronized (result) { result.addImported(category); }
    }

    private static String cut(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, Math.max(0, max - 1)).trim() + "…";
    }
}
