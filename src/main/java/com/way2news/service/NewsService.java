package com.way2news.service;

import com.way2news.dto.ArticleRequest;
import com.way2news.dto.ArticleResponse;
import com.way2news.dto.PageResponse;
import com.way2news.exception.ApiException;
import com.way2news.model.Article;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.ReadingHistoryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class NewsService {

    private final ArticleRepository articleRepository;
    private final ReadingHistoryRepository historyRepository;
    private final MongoTemplate mongoTemplate;
    private final CategoryService categoryService;

    public NewsService(ArticleRepository articleRepository,
                       ReadingHistoryRepository historyRepository,
                       MongoTemplate mongoTemplate,
                       CategoryService categoryService) {
        this.articleRepository = articleRepository;
        this.historyRepository = historyRepository;
        this.mongoTemplate = mongoTemplate;
        this.categoryService = categoryService;
    }

    /** Paginated list, newest first. category and q (search text) are optional. */
    public PageResponse<ArticleResponse> list(String category, String q, int page, int size) {
        return list(category, q, null, page, size);
    }

    public PageResponse<ArticleResponse> list(String category, String q, String localArea, int page, int size) {
        return list(category, q, localArea, null, page, size);
    }

    public PageResponse<ArticleResponse> list(String category, String q, String localArea, String language, int page, int size) {
        int p = Math.max(page, 0);
        int s = Math.max(1, Math.min(size, 50));

        String categoryFilter = null;
        if (category != null && !category.isBlank() && !"all".equalsIgnoreCase(category.trim())) {
            categoryFilter = category.trim();
        }

        long total = mongoTemplate.count(buildQuery(categoryFilter, q, localArea, language), Article.class);
        Query query = buildQuery(categoryFilter, q, localArea, language)
                .with(PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "publishedAt")));
        List<Article> items = mongoTemplate.find(query, Article.class);

        List<ArticleResponse> content = new ArrayList<>();
        for (Article a : items) {
            content.add(ArticleMapper.toResponse(a));
        }
        return new PageResponse<>(content, p, s, total);
    }

    public ArticleResponse get(String id) {
        return ArticleMapper.toResponse(find(id));
    }

    public ArticleResponse create(ArticleRequest request, String adminId) {
        Article article = new Article();
        apply(article, request);
        if (article.getPublishedAt() == null) {
            article.setPublishedAt(Instant.now());
        }
        article.setAddedBy(adminId);
        return ArticleMapper.toResponse(articleRepository.save(article));
    }

    public ArticleResponse update(String id, ArticleRequest request, String adminId) {
        Article article = find(id);
        apply(article, request);
        article.setAddedBy(adminId);
        return ArticleMapper.toResponse(articleRepository.save(article));
    }

    public void delete(String id) {
        Article article = find(id);
        articleRepository.delete(article);
        historyRepository.deleteByArticleId(id);
    }

    private Article find(String id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Article not found"));
    }

    private void apply(Article article, ArticleRequest r) {
        article.setTitle(r.getTitle().trim());
        article.setSummary(r.getSummary().trim());
        String content = r.getContent() == null ? "" : r.getContent().trim();
        article.setContent(content.isEmpty() ? null : content);
        article.setCategory(categoryService.canonical(r.getCategory()));
        String source = r.getSource() == null ? "" : r.getSource().trim();
        article.setSource(source.isEmpty() ? "Way2News Desk" : source);

        String image = r.getImageUrl() == null ? "" : r.getImageUrl().trim();
        if (!image.isEmpty() && !image.startsWith("http://") && !image.startsWith("https://")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Image URL must start with http:// or https://");
        }
        article.setImageUrl(image.isEmpty() ? null : image);

        if (r.getPublishedAt() != null) {
            article.setPublishedAt(r.getPublishedAt());
        }
    }

    private Query buildQuery(String category, String q, String localArea, String language) {
        List<Criteria> parts = new ArrayList<>();
        if (language != null && !language.isBlank()) {
            String normLang = UserService.normalizeLanguage(language);
            if ("English".equalsIgnoreCase(normLang)) {
                parts.add(new Criteria().orOperator(
                        Criteria.where("language").regex("^English$", "i"),
                        Criteria.where("language").exists(false),
                        Criteria.where("language").is(null)));
            } else {
                parts.add(Criteria.where("language").regex("^" + Pattern.quote(normLang) + "$", "i"));
            }
        }
        if (category != null) {
            parts.add(Criteria.where("category").regex("^" + Pattern.quote(category) + "$", "i"));
            if ("local".equalsIgnoreCase(category) && localArea != null && !localArea.isBlank()) {
                String areaRegex = Pattern.quote(localArea.trim());
                parts.add(new Criteria().orOperator(
                        Criteria.where("localArea").regex("^" + areaRegex + "$", "i"),
                        Criteria.where("title").regex(areaRegex, "i"),
                        Criteria.where("summary").regex(areaRegex, "i")));
            }
        }
        if (q != null && !q.isBlank()) {
            String regex = Pattern.quote(q.trim());
            parts.add(new Criteria().orOperator(
                    Criteria.where("title").regex(regex, "i"),
                    Criteria.where("summary").regex(regex, "i")));
        }
        Query query = new Query();
        if (!parts.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(parts.toArray(new Criteria[0])));
        }
        return query;
    }
}
