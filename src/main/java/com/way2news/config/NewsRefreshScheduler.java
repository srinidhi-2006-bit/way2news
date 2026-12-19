package com.way2news.config;

import com.way2news.service.ExternalNewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Fetches fresh headlines in the background (default: every 2 hours) when a News API key is configured. */
@Component
public class NewsRefreshScheduler {

    private static final Logger log = LoggerFactory.getLogger(NewsRefreshScheduler.class);

    private final ExternalNewsService externalNewsService;

    public NewsRefreshScheduler(ExternalNewsService externalNewsService) {
        this.externalNewsService = externalNewsService;
    }

    @Scheduled(initialDelayString = "${news.api.initial-delay-ms}", fixedDelayString = "${news.api.refresh-ms}")
    public void refresh() {
        if (!externalNewsService.isAutoRefresh() || !externalNewsService.isConfigured()) {
            return;
        }
        try {
            externalNewsService.importLatest("scheduler");
        } catch (Exception e) {
            log.warn("Scheduled news import skipped: {}", e.getMessage());
        }
    }
}
