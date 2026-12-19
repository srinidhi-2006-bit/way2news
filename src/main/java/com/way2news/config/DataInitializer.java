package com.way2news.config;

import com.way2news.model.Admin;
import com.way2news.model.Category;
import com.way2news.repository.AdminRepository;
import com.way2news.repository.ArticleRepository;
import com.way2news.repository.CategoryRepository;
import com.way2news.service.ExternalNewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepository;
    private final AdminRepository adminRepository;
    private final ArticleRepository articleRepository;
    private final ExternalNewsService externalNewsService;
    private final PasswordEncoder passwordEncoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(CategoryRepository categoryRepository,
                           AdminRepository adminRepository,
                           ArticleRepository articleRepository,
                           ExternalNewsService externalNewsService,
                           PasswordEncoder passwordEncoder,
                           @Value("${way2news.admin.name}") String adminName,
                           @Value("${way2news.admin.email}") String adminEmail,
                           @Value("${way2news.admin.password}") String adminPassword) {
        this.categoryRepository = categoryRepository;
        this.adminRepository = adminRepository;
        this.articleRepository = articleRepository;
        this.externalNewsService = externalNewsService;
        this.passwordEncoder = passwordEncoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedCategories();
        seedAdmin();
        if (externalNewsService.isConfigured() && articleRepository.count() < 10) {
            try {
                externalNewsService.importLatest("startup");
            } catch (Exception e) {
                log.warn("Initial news sync skipped: {}", e.getMessage());
            }
        }
    }

    private void seedCategories() {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("Politics", "Government, elections and public policy");
        defaults.put("Sports", "Cricket, football, athletics and more");
        defaults.put("Technology", "Gadgets, software, startups and AI");
        defaults.put("Entertainment", "Movies, music, television and culture");
        defaults.put("Local", "Updates from your city and neighbourhood");
        defaults.put("Education", "Exams, admissions, universities and learning");
        defaults.put("Health & Wellness", "Fitness, nutrition, medical updates and mental health");
        defaults.put("Finance", "Personal finance, banking, taxes, mutual funds and markets");
        defaults.put("Business", "Companies, startups, economy, trade and corporate news");
        defaults.put("World", "International affairs, global summits and world events");

        Set<String> allowed = defaults.keySet().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<Category> current = categoryRepository.findAll();
        for (Category c : current) {
            if (!allowed.contains(c.getName().toLowerCase())) {
                categoryRepository.delete(c);
                log.info("Removed unneeded category: {}", c.getName());
            }
        }

        Set<String> existing = categoryRepository.findAll().stream()
                .map(c -> c.getName().toLowerCase())
                .collect(Collectors.toSet());

        int added = 0;
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            if (!existing.contains(entry.getKey().toLowerCase())) {
                categoryRepository.save(new Category(entry.getKey(), entry.getValue()));
                added++;
            }
        }
        if (added > 0) {
            log.info("Added {} categories", added);
        }
    }

    private String seedAdmin() {
        String email = adminEmail.trim().toLowerCase();
        return adminRepository.findByEmail(email).map(Admin::getId).orElseGet(() -> {
            if (adminRepository.count() > 0) {
                return adminRepository.findAll().get(0).getId();
            }
            Admin admin = new Admin();
            admin.setName(adminName);
            admin.setEmail(email);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole("super-admin");
            admin = adminRepository.save(admin);
            log.info("Created default admin account: {}", email);
            return admin.getId();
        });
    }
}
