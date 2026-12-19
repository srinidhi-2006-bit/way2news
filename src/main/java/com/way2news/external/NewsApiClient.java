package com.way2news.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NewsApiClient {

    public static final class RawArticle {
        private final String title;
        private final String description;
        private final String content;
        private final String url;
        private final String imageUrl;
        private final String sourceName;
        private final Instant publishedAt;

        public RawArticle(String title, String description, String content, String url,
                          String imageUrl, String sourceName, Instant publishedAt) {
            this.title = title;
            this.description = description;
            this.content = content;
            this.url = url;
            this.imageUrl = imageUrl;
            this.sourceName = sourceName;
            this.publishedAt = publishedAt;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getContent() { return content; }
        public String getUrl() { return url; }
        public String getImageUrl() { return imageUrl; }
        public String getSourceName() { return sourceName; }
        public Instant getPublishedAt() { return publishedAt; }
    }

    public static class NewsApiException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final int httpStatus;

        public NewsApiException(int httpStatus, String message) {
            super(message);
            this.httpStatus = httpStatus;
        }

        public int getHttpStatus() { return httpStatus; }

        public boolean isFatal() {
            return httpStatus == 401 || httpStatus == 403 || httpStatus == 429;
        }
    }

    private static final Pattern IMG_SRC_PATTERN = Pattern.compile("<img[^>]+src=[\"\']([^\"\']+)[\"\']", Pattern.CASE_INSENSITIVE);
    private static final AtomicInteger ROTATION = new AtomicInteger(0);

    private final ObjectMapper mapper;
    private final HttpClient http;
    private final String provider;
    private final String apiKey;
    private final String baseUrl;
    private final String country;
    private final String language;
    private final String localQuery;
    private final String regionQuery;
    private final int pageSize;

    public NewsApiClient(ObjectMapper mapper,
                         @Value("${news.api.provider}") String provider,
                         @Value("${news.api.key}") String apiKey,
                         @Value("${news.api.base-url}") String baseUrl,
                         @Value("${news.api.country}") String country,
                         @Value("${news.api.language}") String language,
                         @Value("${news.api.local-query}") String localQuery,
                         @Value("${news.api.region-query}") String regionQuery,
                         @Value("${news.api.page-size}") int pageSize) {
        this.mapper = mapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        String rawProvider = provider == null ? "auto" : provider.trim().toLowerCase();
        if (this.apiKey.isEmpty() && ("newsapi".equals(rawProvider) || "gnews".equals(rawProvider) || "auto".equals(rawProvider))) {
            this.provider = "rss";
        } else {
            this.provider = rawProvider;
        }
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim();
        this.country = country == null ? "in" : country.trim().toLowerCase();
        this.language = language == null ? "en" : language.trim().toLowerCase();
        this.localQuery = localQuery == null || localQuery.isBlank() ? "Hyderabad" : localQuery.trim();
        this.regionQuery = regionQuery == null ? "India" : regionQuery.trim();
        this.pageSize = Math.max(1, Math.min(pageSize, 100));
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public boolean isConfigured() { return true; }
    public String getProvider() { return provider; }

    private boolean isRss() { return "rss".equals(provider) || apiKey.isEmpty(); }
    private boolean isNewsApi() { return !isRss() && !"gnews".equals(provider); }

    public List<RawArticle> fetch(String category) {
        return fetch(category, "English");
    }

    public List<RawArticle> fetch(String category, String targetLanguage) {
        String langName = (targetLanguage == null || targetLanguage.isBlank()) ? "English" : targetLanguage.trim();
        if (!"English".equalsIgnoreCase(langName)) {
            return fetchRegionalLanguageRss(category, langName);
        }
        if (isRss()) {
            return fetchRss(category);
        }
        List<RawArticle> items = request(buildUri(category));
        if (items.isEmpty()) {
            items = request(buildFallbackUri(category));
        }
        if (items.isEmpty()) {
            items = fetchRss(category);
        }
        return items;
    }

    public List<RawArticle> fetchLocalForArea(String area) {
        return fetchLocalForArea(area, "English");
    }

    /** Fetches live local news specifically tailored to a user's registered city/area and language. */
    public List<RawArticle> fetchLocalForArea(String area, String targetLanguage) {
        String target = (area == null || area.isBlank()) ? localQuery : area.trim();
        String langName = (targetLanguage == null || targetLanguage.isBlank()) ? "English" : targetLanguage.trim();
        String langCode = languageCode(langName);
        String gl = country.toUpperCase();
        String hl = langCode + "-" + gl;
        String ceid = gl + ":" + langCode;
        String suffix = localizedKeyword("news", langName);
        String feedUrl = "https://news.google.com/rss/search?q=" + enc(target + " " + suffix) + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid;
        try {
            List<RawArticle> parsed = fetchSingleRss(feedUrl);
            Collections.shuffle(parsed);
            return parsed.size() > pageSize ? parsed.subList(0, pageSize) : parsed;
        } catch (Exception e) {
            return fetch("Local", langName);
        }
    }

    private List<RawArticle> fetchRegionalLanguageRss(String category, String langName) {
        String langCode = languageCode(langName);
        String gl = country.toUpperCase();
        String hl = langCode + "-" + gl;
        String ceid = gl + ":" + langCode;
        String queryTerm = localizedCategoryQuery(category, langName);
        List<RawArticle> combined = new ArrayList<>();
        try {
            String feedUrl = "https://news.google.com/rss/search?q=" + enc(queryTerm) + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid;
            combined.addAll(fetchSingleRss(feedUrl));
        } catch (Exception ignored) {
        }
        if (combined.size() < pageSize) {
            try {
                String fallbackTerm = localizedKeyword("default", langName);
                String fallbackUrl = "https://news.google.com/rss/search?q=" + enc(fallbackTerm) + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid;
                combined.addAll(fetchSingleRss(fallbackUrl));
            } catch (Exception ignored) {
            }
        }
        Collections.shuffle(combined);
        int limit = Math.max(pageSize, 15);
        return combined.size() > limit ? combined.subList(0, limit) : combined;
    }

    private static String languageCode(String langName) {
        if (langName == null) return "en";
        switch (langName.trim().toLowerCase()) {
            case "telugu":
            case "te":
                return "te";
            case "hindi":
            case "hi":
                return "hi";
            case "tamil":
            case "ta":
                return "ta";
            case "malayalam":
            case "ml":
                return "ml";
            case "marathi":
            case "mr":
                return "mr";
            default:
                return "en";
        }
    }

    private String localizedKeyword(String key, String langName) {
        String l = langName == null ? "english" : langName.trim().toLowerCase();
        if ("telugu".equals(l)) {
            switch (key) {
                case "politics": return "రాజకీయాలు వార్తలు";
                case "sports": return "క్రీడలు క్రికెట్ వార్తలు";
                case "technology": return "టెక్నాలజీ వార్తలు";
                case "entertainment": return "సినిమా వినోదం వార్తలు";
                case "local": return localQuery + " తెలంగాణ వార్తలు";
                case "education": return "విద్య ఉద్యోగాలు పరీక్షలు వార్తలు";
                case "health & wellness": return "ఆరోగ్యం వార్తలు";
                case "finance": return "ఫైనాన్స్ బ్యాంకింగ్ మార్కెట్ వార్తలు";
                case "business": return "వ్యాపారం బిజినెస్ వార్తలు";
                default: return "తాజా వార్తలు";
            }
        }
        if ("hindi".equals(l)) {
            switch (key) {
                case "politics": return "राजनीति समाचार";
                case "sports": return "खेल क्रिकेट समाचार";
                case "technology": return "टेक्नोलॉजी समाचार";
                case "entertainment": return "मनोरंजन बॉलीवुड समाचार";
                case "local": return localQuery + " स्थानीय समाचार";
                case "education": return "शिक्षा परीक्षा समाचार";
                case "health & wellness": return "स्वास्थ्य समाचार";
                case "finance": return "फाइनेंस बैंकिंग शेयर बाजार समाचार";
                case "business": return "बिजनेस व्यापार समाचार";
                default: return "ताज़ा समाचार";
            }
        }
        if ("tamil".equals(l)) {
            switch (key) {
                case "politics": return "அரசியல் செய்திகள்";
                case "sports": return "விளையாட்டு கிரிக்கெட் செய்திகள்";
                case "technology": return "தொழில்நுட்பம் செய்திகள்";
                case "entertainment": return "சினிமா பொழுதுபோக்கு செய்திகள்";
                case "local": return "உள்ளூர் செய்திகள்";
                case "education": return "கல்வி வேலைவாய்ப்பு செய்திகள்";
                case "health & wellness": return "ஆரோக்கியம் செய்திகள்";
                case "finance": return "நிதி வங்கி செய்திகள்";
                case "business": return "வணிகம் செய்திகள்";
                default: return "செய்திகள்";
            }
        }
        if ("malayalam".equals(l)) {
            switch (key) {
                case "politics": return "രാഷ്ട്രീയം വാർത്തകൾ";
                case "sports": return "കായികം ക്രിക്കറ്റ് വാർത്തകൾ";
                case "technology": return "ടെക്നോളജി വാർത്തകൾ";
                case "entertainment": return "സിനിമ വിനോദം വാർത്തകൾ";
                case "local": return "പ്രാദേശിക വാർത്തകൾ";
                case "education": return "വിദ്യാഭ്യാസം വാർത്തകൾ";
                case "health & wellness": return "ആരോഗ്യം വാർത്തകൾ";
                case "finance": return "സാമ്പത്തികം ബാങ്കിംഗ് വാർത്തകൾ";
                case "business": return "ബിസിനസ് വാർത്തകൾ";
                default: return "വാർത്തകൾ";
            }
        }
        if ("marathi".equals(l)) {
            switch (key) {
                case "politics": return "राजकारण बातम्या";
                case "sports": return "क्रीडा क्रिकेट बातम्या";
                case "technology": return "तंत्रज्ञान बातम्या";
                case "entertainment": return "मनोरंजन बातम्या";
                case "local": return "स्थानिक बातम्या";
                case "education": return "शिक्षण बातम्या";
                case "health & wellness": return "आरोग्य बातम्या";
                case "finance": return "अर्थ बँकिंग बातम्या";
                case "business": return "व्यापार बिझनेस बातम्या";
                default: return "बातम्या";
            }
        }
        return "news";
    }

    private String localizedCategoryQuery(String category, String langName) {
        String key = category == null ? "" : category.trim().toLowerCase();
        return localizedKeyword(key, langName);
    }

    private List<String> feedUrlsFor(String category) {
        String key = category == null ? "" : category.trim().toLowerCase();
        String gl = country.toUpperCase();
        String hl = language + "-" + gl;
        String ceid = gl + ":" + language;
        String region = regionQuery.isEmpty() ? "India" : regionQuery;

        List<String> urls = new ArrayList<>();
        switch (key) {
            case "politics":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/-2128936835.cms");
                urls.add("https://www.thehindu.com/news/national/feeder/default.rss");
                urls.add("https://news.google.com/rss/search?q=" + enc(region + " politics parliament cabinet") + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid);
                break;
            case "sports":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/4719148.cms");
                urls.add("https://www.thehindu.com/sport/feeder/default.rss");
                urls.add("https://feeds.bbci.co.uk/sport/rss.xml");
                break;
            case "technology":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/66949542.cms");
                urls.add("https://feeds.bbci.co.uk/news/technology/rss.xml");
                urls.add("https://www.thehindu.com/sci-tech/technology/feeder/default.rss");
                break;
            case "entertainment":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/1081479906.cms");
                urls.add("https://www.thehindu.com/entertainment/feeder/default.rss");
                urls.add("https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml");
                break;
            case "local":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/-2128816011.cms");
                urls.add("https://www.thehindu.com/news/cities/Hyderabad/feeder/default.rss");
                urls.add("https://news.google.com/rss/search?q=" + enc(localQuery + " Telangana news") + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid);
                break;
            case "education":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/913168846.cms");
                urls.add("https://www.thehindu.com/education/feeder/default.rss");
                urls.add("https://news.google.com/rss/search?q=" + enc(region + " education exams universities") + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid);
                break;
            case "health & wellness":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/3908999.cms");
                urls.add("https://www.thehindu.com/sci-tech/health/feeder/default.rss");
                urls.add("https://feeds.bbci.co.uk/news/health/rss.xml");
                break;
            case "finance":
                urls.add("https://economictimes.indiatimes.com/wealth/rssfeeds/837555174.cms");
                urls.add("https://www.thehindu.com/business/markets/feeder/default.rss");
                urls.add("https://news.google.com/rss/search?q=" + enc(region + " personal finance banking stock market") + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid);
                break;
            case "business":
                urls.add("https://timesofindia.indiatimes.com/rssfeeds/1898055.cms");
                urls.add("https://www.thehindu.com/business/feeder/default.rss");
                urls.add("https://feeds.bbci.co.uk/news/business/rss.xml");
                break;
            default:
                urls.add("https://timesofindia.indiatimes.com/rssfeedstopstories.cms");
                urls.add("https://news.google.com/rss/search?q=" + enc(region + " " + key) + "&hl=" + hl + "&gl=" + gl + "&ceid=" + ceid);
        }
        return urls;
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private List<RawArticle> fetchRss(String category) {
        List<String> feeds = feedUrlsFor(category);
        int idx = Math.floorMod(ROTATION.getAndIncrement(), feeds.size());
        List<RawArticle> collected = new ArrayList<>();

        for (int attempt = 0; attempt < feeds.size(); attempt++) {
            String feedUrl = feeds.get((idx + attempt) % feeds.size());
            try {
                List<RawArticle> items = fetchSingleRss(feedUrl);
                collected.addAll(items);
                if (collected.size() >= pageSize) {
                    break;
                }
            } catch (Exception ignored) {
            }
        }
        Collections.shuffle(collected);
        return collected.size() > pageSize ? collected.subList(0, pageSize) : collected;
    }

    private List<RawArticle> fetchSingleRss(String feedUrl) throws IOException, InterruptedException {
        URI uri = URI.create(feedUrl);
        String defaultSource = hostToSourceName(uri.getHost());

        HttpRequest req = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(6))
                .header("Accept", "application/rss+xml, application/xml, text/xml")
                .header("User-Agent", "Mozilla/5.0 (compatible; Way2NewsClone/1.0)")
                .header("Cache-Control", "no-cache")
                .GET()
                .build();

        HttpResponse<String> response = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new NewsApiException(response.statusCode(), "RSS feed returned HTTP " + response.statusCode());
        }
        return parseRss(response.body(), defaultSource);
    }

    private static String hostToSourceName(String host) {
        if (host == null) return "Live News";
        String h = host.toLowerCase();
        if (h.contains("economictimes")) return "Economic Times";
        if (h.contains("timesofindia")) return "Times of India";
        if (h.contains("thehindu")) return "The Hindu";
        if (h.contains("bbci.co.uk") || h.contains("bbc.")) return "BBC News";
        if (h.contains("ndtv")) return "NDTV";
        if (h.contains("google")) return "Google News";
        return host;
    }

    private List<RawArticle> parseRss(String xml, String defaultSource) {
        List<RawArticle> list = new ArrayList<>();
        if (xml == null || xml.isBlank()) {
            return list;
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            Document doc = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            NodeList items = doc.getElementsByTagName("item");
            int limit = Math.min(items.getLength(), 30);
            for (int i = 0; i < limit; i++) {
                Element item = (Element) items.item(i);
                String rawTitle = tagText(item, "title");
                String link = tagText(item, "link");
                String rawDesc = tagText(item, "description");
                String pubDate = tagText(item, "pubDate");
                String sourceName = tagText(item, "source");

                if (rawTitle != null && sourceName != null && rawTitle.endsWith(" - " + sourceName)) {
                    rawTitle = rawTitle.substring(0, rawTitle.length() - (" - " + sourceName).length()).trim();
                } else if (rawTitle != null && rawTitle.contains(" - ")) {
                    int idx = rawTitle.lastIndexOf(" - ");
                    if (sourceName == null) {
                        sourceName = rawTitle.substring(idx + 3).trim();
                    }
                    rawTitle = rawTitle.substring(0, idx).trim();
                }
                if (sourceName == null || sourceName.isBlank()) {
                    sourceName = defaultSource;
                }

                String imageUrl = extractImageUrl(item, rawDesc);
                String cleanSummary = clean(rawDesc);
                if (cleanSummary != null && sourceName != null && cleanSummary.endsWith(sourceName)) {
                    cleanSummary = cleanSummary.substring(0, cleanSummary.length() - sourceName.length()).trim();
                }
                if (cleanSummary == null || cleanSummary.length() < 15) {
                    cleanSummary = rawTitle;
                }
                String fullContent = buildRichBody(rawTitle, cleanSummary, sourceName);

                list.add(new RawArticle(
                        rawTitle,
                        cleanSummary,
                        fullContent,
                        link,
                        imageUrl,
                        sourceName,
                        parseRssDate(pubDate)
                ));
            }
        } catch (Exception e) {
            throw new NewsApiException(200, "Failed to parse RSS feed: " + e.getMessage());
        }
        return list;
    }

    private static String buildRichBody(String title, String summary, String source) {
        String src = (source == null || source.isBlank()) ? "news desk" : source;
        if (summary != null && !summary.equalsIgnoreCase(title) && summary.length() > 40) {
            return summary + "\n\nPublished by " + src + ". Open the source link below for complete coverage.";
        }
        return (title == null ? "" : title + ".") + "\n\nReported by " + src + ". Click 'Read at source' below for full details.";
    }

    private static String extractImageUrl(Element item, String rawDesc) {
        NodeList enclosures = item.getElementsByTagName("enclosure");
        for (int i = 0; i < enclosures.getLength(); i++) {
            Element enc = (Element) enclosures.item(i);
            String url = enc.getAttribute("url");
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                return url;
            }
        }
        NodeList media = item.getElementsByTagName("media:content");
        for (int i = 0; i < media.getLength(); i++) {
            Element m = (Element) media.item(i);
            String url = m.getAttribute("url");
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                return url;
            }
        }
        NodeList thumb = item.getElementsByTagName("media:thumbnail");
        for (int i = 0; i < thumb.getLength(); i++) {
            Element m = (Element) thumb.item(i);
            String url = m.getAttribute("url");
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                return url;
            }
        }
        if (rawDesc != null) {
            Matcher m = IMG_SRC_PATTERN.matcher(rawDesc);
            if (m.find()) {
                String url = m.group(1);
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    return url;
                }
            }
        }
        return null;
    }

    private static String tagText(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() == 0) {
            return null;
        }
        String text = list.item(0).getTextContent();
        return text == null ? null : text.trim();
    }

    private static Instant parseRssDate(String value) {
        if (value == null || value.isBlank()) {
            return Instant.now();
        }
        try {
            return ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
        } catch (Exception e) {
            return Instant.now();
        }
    }

    private List<RawArticle> request(URI uri) {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(6))
                .header("Accept", "application/json")
                .header("User-Agent", "Way2NewsClone/1.0")
                .GET();
        if (isNewsApi()) {
            request.header("X-Api-Key", apiKey);
        }

        HttpResponse<String> response;
        try {
            response = http.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new NewsApiException(0, "Could not reach the news provider (" + e.getClass().getSimpleName() + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NewsApiException(0, "News request was interrupted");
        }

        JsonNode root = parse(response.body());
        int status = response.statusCode();
        if (status != 200) {
            throw new NewsApiException(status, describeError(status, root));
        }
        return readArticles(root);
    }

    URI buildUri(String category) {
        String base = baseUrlOrDefault();
        String name = category == null ? "" : category.trim();
        String key = name.toLowerCase();
        Map<String, String> params = new LinkedHashMap<>();
        String path;

        if (isNewsApi()) {
            path = "/top-headlines";
            params.put("country", country);
            params.put("pageSize", String.valueOf(pageSize));
            switch (key) {
                case "sports": params.put("category", "sports"); break;
                case "technology": params.put("category", "technology"); break;
                case "entertainment": params.put("category", "entertainment"); break;
                case "business":
                case "finance": params.put("category", "business"); break;
                case "politics": params.put("q", "politics"); break;
                case "local": params.put("q", localQuery); break;
                default: params.put("q", name.isEmpty() ? "news" : name);
            }
        } else {
            path = "/top-headlines";
            params.put("lang", language);
            params.put("country", country);
            params.put("max", String.valueOf(pageSize));
            switch (key) {
                case "sports": params.put("category", "sports"); break;
                case "technology": params.put("category", "technology"); break;
                case "entertainment": params.put("category", "entertainment"); break;
                case "business":
                case "finance": params.put("category", "business"); break;
                case "politics": params.put("category", "nation"); break;
                case "local": path = "/search"; params.put("q", localQuery); break;
                default: path = "/search"; params.put("q", name.isEmpty() ? "news" : name);
            }
            params.put("apikey", apiKey);
        }

        return toUri(base, path, params);
    }

    URI buildFallbackUri(String category) {
        String base = baseUrlOrDefault();
        String name = category == null ? "" : category.trim();
        String key = name.toLowerCase();
        String region = regionQuery.isEmpty() ? "" : regionQuery + " ";
        String query;
        switch (key) {
            case "politics": query = region + "politics"; break;
            case "sports": query = region + "sports"; break;
            case "technology": query = region + "technology"; break;
            case "entertainment": query = region + "entertainment"; break;
            case "local": query = localQuery; break;
            default: query = region + (name.isEmpty() ? "news" : name);
        }
        Map<String, String> params = new LinkedHashMap<>();
        String path;
        if (isNewsApi()) {
            path = "/everything";
            params.put("q", query);
            params.put("language", language);
            params.put("sortBy", "publishedAt");
            params.put("pageSize", String.valueOf(pageSize));
        } else {
            path = "/search";
            params.put("q", query);
            params.put("lang", language);
            params.put("country", country);
            params.put("max", String.valueOf(pageSize));
            params.put("apikey", apiKey);
        }
        return toUri(base, path, params);
    }

    private String baseUrlOrDefault() {
        String base = !baseUrl.isEmpty() ? baseUrl : (isNewsApi() ? "https://newsapi.org/v2" : "https://gnews.io/api/v4");
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    private static URI toUri(String base, String path, Map<String, String> params) {
        StringBuilder url = new StringBuilder(base).append(path).append('?');
        boolean first = true;
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (!first) {
                url.append('&');
            }
            first = false;
            url.append(e.getKey()).append('=').append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }
        return URI.create(url.toString());
    }

    private JsonNode parse(String body) {
        try {
            return mapper.readTree(body == null || body.isBlank() ? "{}" : body);
        } catch (IOException e) {
            return mapper.createObjectNode();
        }
    }

    private String describeError(int status, JsonNode root) {
        String detail = null;
        if (root.hasNonNull("message")) {
            detail = root.get("message").asText();
        } else if (root.has("errors") && root.get("errors").isArray() && root.get("errors").size() > 0) {
            List<String> parts = new ArrayList<>();
            for (JsonNode n : root.get("errors")) {
                parts.add(n.asText());
            }
            detail = String.join("; ", parts);
        }
        String prefix;
        if (status == 401 || status == 403) {
            prefix = "API key rejected - check NEWS_API_KEY and your plan";
        } else if (status == 429) {
            prefix = "request limit reached for your plan - try again later";
        } else {
            prefix = "provider returned HTTP " + status;
        }
        return detail == null || detail.isBlank() ? prefix : prefix + " (" + detail + ")";
    }

    private List<RawArticle> readArticles(JsonNode root) {
        JsonNode array = root.path("articles");
        if (!array.isArray()) {
            throw new NewsApiException(200, "Unexpected response from the news provider");
        }
        List<RawArticle> result = new ArrayList<>();
        for (JsonNode n : array) {
            String image = text(n, "urlToImage");
            if (image == null) {
                image = text(n, "image");
            }
            result.add(new RawArticle(
                    text(n, "title"),
                    text(n, "description"),
                    text(n, "content"),
                    text(n, "url"),
                    image,
                    n.path("source").hasNonNull("name") ? n.path("source").get("name").asText() : null,
                    parseTime(text(n, "publishedAt"))));
        }
        return result;
    }

    private static String text(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private static Instant parseTime(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    public static String clean(String raw) {
        if (raw == null) {
            return null;
        }
        String t = raw.replaceAll("<[^>]*>", " ")
                .replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&apos;", "'").replace("&lt;", "<").replace("&gt;", ">")
                .replaceAll("\\s*\\[\\+\\d+ chars\\]\\s*$", "")
                .replaceAll("\\s+", " ")
                .trim();
        return t.isEmpty() ? null : t;
    }
}
