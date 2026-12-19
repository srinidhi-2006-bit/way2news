package com.way2news.service;

import com.way2news.model.Article;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Rule-based, fully transparent ranking used by the personalization engine (no black-box model).
 *
 * score = 0.6 * categoryAffinity + 0.4 * recency - (alreadyRead ? 0.5 : 0)
 *
 *  - categoryAffinity: categories the user follows / reads more often rank higher
 *        (readsInCategory + 1 if followed) / (totalReads + number of followed categories)
 *  - recency: newer articles rank higher inside a category  ->  1 / (1 + ageInDays)
 *  - articles that were already read are pushed down so the feed keeps showing new stories
 */
public final class FeedRanker {

    public static final double WEIGHT_AFFINITY = 0.6;
    public static final double WEIGHT_RECENCY = 0.4;
    public static final double READ_PENALTY = 0.5;

    private FeedRanker() { }

    /** An article together with its score and a human readable reason. */
    public static class Scored {
        private final Article article;
        private final double score;
        private final boolean read;
        private final String reason;

        public Scored(Article article, double score, boolean read, String reason) {
            this.article = article;
            this.score = score;
            this.read = read;
            this.reason = reason;
        }

        public Article getArticle() { return article; }
        public double getScore() { return score; }
        public boolean isRead() { return read; }
        public String getReason() { return reason; }
    }

    /**
     * @param candidates       recent articles of the categories being considered
     * @param readsByCategory  how many articles the user has read per category
     * @param readArticleIds   ids of the articles the user has already read
     * @param preferred        categories the user follows (may be empty = cold start)
     * @param now              "current time" (passed in so the method is easy to test)
     */
    public static List<Scored> rank(List<Article> candidates,
                                    Map<String, Long> readsByCategory,
                                    Set<String> readArticleIds,
                                    Collection<String> preferred,
                                    Instant now) {
        Set<String> followed = new HashSet<>(preferred);

        Set<String> categoriesInPlay = new HashSet<>();
        for (Article a : candidates) {
            categoriesInPlay.add(a.getCategory());
        }
        double totalReads = 0;
        for (String c : categoriesInPlay) {
            totalReads += readsByCategory.getOrDefault(c, 0L);
        }
        double smoothing = followed.isEmpty() ? categoriesInPlay.size() : followed.size();
        double denominator = totalReads + smoothing;
        if (denominator <= 0) {
            denominator = 1;
        }

        List<Scored> scored = new ArrayList<>();
        for (Article a : candidates) {
            String category = a.getCategory();
            long reads = readsByCategory.getOrDefault(category, 0L);
            boolean isFollowed = followed.isEmpty() || followed.contains(category);

            double affinity = (reads + (isFollowed ? 1.0 : 0.0)) / denominator;

            Instant published = a.getPublishedAt() == null ? now : a.getPublishedAt();
            double ageDays = Math.max(0.0, Duration.between(published, now).toMinutes() / 1440.0);
            double recency = 1.0 / (1.0 + ageDays);

            boolean read = a.getId() != null && readArticleIds.contains(a.getId());
            double score = WEIGHT_AFFINITY * affinity + WEIGHT_RECENCY * recency - (read ? READ_PENALTY : 0.0);

            String reason;
            if (followed.contains(category)) {
                reason = "Because you follow " + category;
            } else if (reads > 0) {
                reason = "Because you read " + category + " stories";
            } else {
                reason = "Latest in " + category;
            }
            scored.add(new Scored(a, score, read, reason));
        }

        scored.sort(Comparator
                .comparingDouble(Scored::getScore).reversed()
                .thenComparing((Scored s) -> s.getArticle().getPublishedAt() == null ? now : s.getArticle().getPublishedAt(),
                        Comparator.reverseOrder()));
        return scored;
    }
}
