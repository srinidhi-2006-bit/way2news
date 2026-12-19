package com.way2news.service;

import com.way2news.model.Article;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pure unit test of the personalization rule - needs no database. */
class FeedRankerTest {

    private static Article article(String id, String category, long hoursOld, Instant now) {
        Article a = new Article();
        a.setId(id);
        a.setTitle(id);
        a.setCategory(category);
        a.setPublishedAt(now.minus(Duration.ofHours(hoursOld)));
        return a;
    }

    private static List<String> ids(List<FeedRanker.Scored> ranked) {
        List<String> result = new ArrayList<>();
        for (FeedRanker.Scored s : ranked) {
            result.add(s.getArticle().getId());
        }
        return result;
    }

    @Test
    void mostReadFollowedCategoryComesFirstAndNewerBeatsOlder() {
        Instant now = Instant.now();
        List<Article> candidates = List.of(
                article("tech-new", "Technology", 2, now),
                article("tech-old", "Technology", 90, now),
                article("sport-new", "Sports", 1, now));
        Map<String, Long> reads = new HashMap<>();
        reads.put("Technology", 4L);

        List<String> order = ids(FeedRanker.rank(candidates, reads, new HashSet<>(), List.of("Technology", "Sports"), now));

        assertEquals("tech-new", order.get(0));
        assertTrue(order.indexOf("tech-new") < order.indexOf("tech-old"));
    }

    @Test
    void alreadyReadArticlesAreMovedToTheEnd() {
        Instant now = Instant.now();
        List<Article> candidates = List.of(
                article("read-one", "Sports", 1, now),
                article("fresh", "Sports", 30, now));
        Set<String> readIds = Set.of("read-one");

        List<FeedRanker.Scored> ranked = FeedRanker.rank(candidates, new HashMap<>(), readIds, List.of("Sports"), now);

        assertEquals("fresh", ranked.get(0).getArticle().getId());
        assertTrue(ranked.get(1).isRead());
    }

    @Test
    void coldStartFallsBackToNewestFirst() {
        Instant now = Instant.now();
        List<Article> candidates = List.of(
                article("old", "Local", 48, now),
                article("new", "Politics", 1, now));

        List<String> order = ids(FeedRanker.rank(candidates, new HashMap<>(), new HashSet<>(), new ArrayList<>(), now));

        assertEquals("new", order.get(0));
    }

    @Test
    void reasonExplainsWhyAnArticleWasChosen() {
        Instant now = Instant.now();
        List<Article> candidates = List.of(article("a", "Sports", 1, now));

        List<FeedRanker.Scored> ranked = FeedRanker.rank(candidates, new HashMap<>(), new HashSet<>(), List.of("Sports"), now);

        assertEquals("Because you follow Sports", ranked.get(0).getReason());
    }
}
