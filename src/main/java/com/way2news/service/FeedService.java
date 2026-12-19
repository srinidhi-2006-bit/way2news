package com.way2news.service;

import com.way2news.dto.ArticleResponse;
import com.way2news.model.Article;
import com.way2news.model.Preference;
import com.way2news.model.ReadingHistory;
import com.way2news.model.User;
import com.way2news.repository.PreferenceRepository;
import com.way2news.repository.ReadingHistoryRepository;
import com.way2news.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Personalization engine: combines the categories a user follows, their registered local area,
 * and reading history to build a short-form news feed.
 */
@Service
public class FeedService {

    private static final int REFINE_THRESHOLD = 3;
    private static final int CANDIDATE_LIMIT = 250;

    private final PreferenceRepository preferenceRepository;
    private final ReadingHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public FeedService(PreferenceRepository preferenceRepository,
                       ReadingHistoryRepository historyRepository,
                       UserRepository userRepository,
                       MongoTemplate mongoTemplate) {
        this.preferenceRepository = preferenceRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<ArticleResponse> feed(String userId, int limit) {
        return feed(userId, null, limit);
    }

    public List<ArticleResponse> feed(String userId, String overrideLanguage, int limit) {
        int max = Math.max(1, Math.min(limit, 50));

        // 1. categories, localArea & preferredLanguage the user follows
        List<String> preferred = new ArrayList<>();
        String userLocalArea = null;
        String userLanguage = (overrideLanguage != null && !overrideLanguage.isBlank()) ? overrideLanguage : null;
        Preference preference = preferenceRepository.findByUserId(userId).orElse(null);
        if (preference != null) {
            if (preference.getCategories() != null) {
                preferred.addAll(preference.getCategories());
            }
            userLocalArea = preference.getLocalArea();
            if (userLanguage == null) {
                userLanguage = preference.getLanguage();
            }
        }
        User userDoc = userRepository.findById(userId).orElse(null);
        if (userDoc != null) {
            if (userLocalArea == null || userLocalArea.isBlank()) {
                userLocalArea = userDoc.getLocalArea();
            }
            if (userLanguage == null || userLanguage.isBlank()) {
                userLanguage = userDoc.getPreferredLanguage();
            }
        }
        String normLang = UserService.normalizeLanguage(userLanguage);

        // 2. reading history -> reads per category + already read articles
        Map<String, Long> readsByCategory = new HashMap<>();
        Set<String> readIds = new HashSet<>();
        for (ReadingHistory h : historyRepository.findByUserId(userId)) {
            if (h.getCategory() != null) {
                readsByCategory.merge(h.getCategory(), 1L, Long::sum);
            }
            readIds.add(h.getArticleId());
        }

        // 3. candidate categories = followed ones + categories the user keeps reading
        Set<String> categories = new LinkedHashSet<>(preferred);
        for (Map.Entry<String, Long> e : readsByCategory.entrySet()) {
            if (e.getValue() >= REFINE_THRESHOLD) {
                categories.add(e.getKey());
            }
        }

        // 4. recent articles of those categories (cold start: all categories)
        Query query = new Query()
                .with(Sort.by(Sort.Direction.DESC, "publishedAt"))
                .limit(CANDIDATE_LIMIT);
        List<Criteria> feedCriteria = new ArrayList<>();
        if (!categories.isEmpty()) {
            feedCriteria.add(Criteria.where("category").in(categories));
        }
        if ("English".equalsIgnoreCase(normLang)) {
            feedCriteria.add(new Criteria().orOperator(
                    Criteria.where("language").regex("^English$", "i"),
                    Criteria.where("language").exists(false),
                    Criteria.where("language").is(null)));
        } else {
            feedCriteria.add(Criteria.where("language").regex("^" + java.util.regex.Pattern.quote(normLang) + "$", "i"));
        }
        query.addCriteria(new Criteria().andOperator(feedCriteria.toArray(new Criteria[0])));
        List<Article> rawCandidates = mongoTemplate.find(query, Article.class);

        // Filter Local articles to match the user's registered local area when set
        List<Article> candidates = new ArrayList<>();
        String areaLower = (userLocalArea != null && !userLocalArea.isBlank()) ? userLocalArea.trim().toLowerCase() : null;
        for (Article a : rawCandidates) {
            if ("Local".equalsIgnoreCase(a.getCategory()) && areaLower != null) {
                boolean matchesTag = a.getLocalArea() != null && a.getLocalArea().trim().equalsIgnoreCase(areaLower);
                boolean matchesText = (a.getTitle() != null && a.getTitle().toLowerCase().contains(areaLower))
                        || (a.getSummary() != null && a.getSummary().toLowerCase().contains(areaLower));
                if (!matchesTag && !matchesText) {
                    continue;
                }
            }
            candidates.add(a);
        }

        // 5. rank and return the top articles
        List<FeedRanker.Scored> ranked = FeedRanker.rank(candidates, readsByCategory, readIds, preferred, Instant.now());
        List<ArticleResponse> result = new ArrayList<>();
        for (FeedRanker.Scored s : ranked) {
            if (result.size() >= max) {
                break;
            }
            ArticleResponse r = ArticleMapper.toResponse(s.getArticle());
            r.setReason(s.getReason());
            r.setRead(s.isRead());
            result.add(r);
        }
        return result;
    }
}
