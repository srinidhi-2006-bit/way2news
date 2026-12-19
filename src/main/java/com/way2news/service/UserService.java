package com.way2news.service;

import com.way2news.dto.RegisterRequest;
import com.way2news.dto.UserInfo;
import com.way2news.exception.ApiException;
import com.way2news.model.Preference;
import com.way2news.model.User;
import com.way2news.repository.AdminRepository;
import com.way2news.repository.PreferenceRepository;
import com.way2news.repository.UserRepository;
import com.way2news.security.AppPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PreferenceRepository preferenceRepository;
    private final CategoryService categoryService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       AdminRepository adminRepository,
                       PreferenceRepository preferenceRepository,
                       CategoryService categoryService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.preferenceRepository = preferenceRepository;
        this.categoryService = categoryService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserInfo register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email) || adminRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }
        List<String> categories = categoryService.normalize(request.getCategories());
        String localArea = normalizeArea(request.getLocalArea());
        String language = normalizeLanguage(request.getPreferredLanguage());

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setLocalArea(localArea);
        user.setPreferredLanguage(language);
        user.setPreferredCategories(categories);
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        savePreference(user.getId(), localArea, language, categories);
        return toInfo(user);
    }

    public UserInfo getInfo(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return toInfo(user);
    }

    /** Info for whoever is logged in (normal user or admin). */
    public UserInfo infoFor(AppPrincipal principal) {
        if (principal.isAdmin()) {
            return new UserInfo(principal.getId(), principal.getName(), principal.getEmail(), "ADMIN", null, "English", new ArrayList<>());
        }
        return getInfo(principal.getId());
    }

    public UserInfo updatePreferences(String userId, List<String> requestedCategories, String requestedLocalArea, String requestedLanguage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        List<String> categories = categoryService.normalize(requestedCategories);
        String localArea = requestedLocalArea != null && !requestedLocalArea.isBlank()
                ? normalizeArea(requestedLocalArea)
                : user.getLocalArea();
        String language = requestedLanguage != null && !requestedLanguage.isBlank()
                ? normalizeLanguage(requestedLanguage)
                : user.getPreferredLanguage();
        user.setPreferredCategories(categories);
        user.setLocalArea(localArea);
        user.setPreferredLanguage(language);
        user = userRepository.save(user);
        savePreference(userId, localArea, language, categories);
        return toInfo(user);
    }

    public UserInfo updateLanguage(String userId, String requestedLanguage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        String language = normalizeLanguage(requestedLanguage);
        user.setPreferredLanguage(language);
        user = userRepository.save(user);
        savePreference(userId, user.getLocalArea(), language, user.getPreferredCategories());
        return toInfo(user);
    }

    public String getLocalArea(String userId) {
        if (userId == null || userId.isBlank()) {
            return null;
        }
        return userRepository.findById(userId).map(User::getLocalArea).orElse(null);
    }

    public String getPreferredLanguage(String userId) {
        if (userId == null || userId.isBlank()) {
            return "English";
        }
        return userRepository.findById(userId).map(User::getPreferredLanguage).orElse("English");
    }

    public static String normalizeLanguage(String lang) {
        if (lang == null || lang.isBlank()) {
            return "English";
        }
        String key = lang.trim().toLowerCase();
        switch (key) {
            case "te":
            case "telugu":
                return "Telugu";
            case "hi":
            case "hindi":
                return "Hindi";
            case "ta":
            case "tamil":
                return "Tamil";
            case "kn":
            case "kannada":
                return "Kannada";
            case "ml":
            case "malayalam":
                return "Malayalam";
            case "mr":
            case "marathi":
                return "Marathi";
            default:
                return "English";
        }
    }

    private static String normalizeArea(String area) {
        if (area == null || area.isBlank()) {
            return "Hyderabad";
        }
        String trimmed = area.trim();
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }

    private void savePreference(String userId, String localArea, String language, List<String> categories) {
        Preference preference = preferenceRepository.findByUserId(userId).orElseGet(Preference::new);
        preference.setUserId(userId);
        preference.setLocalArea(localArea);
        preference.setLanguage(language);
        preference.setCategories(new ArrayList<>(categories));
        preference.setUpdatedAt(Instant.now());
        preferenceRepository.save(preference);
    }

    private UserInfo toInfo(User user) {
        return new UserInfo(user.getId(), user.getName(), user.getEmail(), "USER", user.getLocalArea(), user.getPreferredLanguage(), user.getPreferredCategories());
    }
}
