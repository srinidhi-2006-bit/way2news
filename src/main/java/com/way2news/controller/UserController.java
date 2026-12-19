package com.way2news.controller;

import com.way2news.dto.PreferenceRequest;
import com.way2news.dto.UserInfo;
import com.way2news.security.CurrentUser;
import com.way2news.service.ExternalNewsService;
import com.way2news.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/users/{id}, PUT /api/users/{id}/preferences */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ExternalNewsService externalNewsService;

    public UserController(UserService userService, ExternalNewsService externalNewsService) {
        this.userService = userService;
        this.externalNewsService = externalNewsService;
    }

    @GetMapping("/{id}")
    public UserInfo get(@PathVariable("id") String id) {
        CurrentUser.requireSelfOrAdmin(id);
        return userService.getInfo(id);
    }

    @PutMapping("/{id}/language")
    public UserInfo updateLanguage(@PathVariable("id") String id,
                                   @RequestBody java.util.Map<String, String> body) {
        CurrentUser.requireSelfOrAdmin(id);
        UserInfo info = userService.updateLanguage(id, body.get("language"));
        if (info.getLocalArea() != null) {
            externalNewsService.syncLocalArea(info.getLocalArea(), info.getPreferredLanguage());
        }
        externalNewsService.syncLanguage(info.getPreferredLanguage());
        return info;
    }

    @PutMapping("/{id}/preferences")
    public UserInfo updatePreferences(@PathVariable("id") String id,
                                      @Valid @RequestBody PreferenceRequest request) {
        CurrentUser.requireSelfOrAdmin(id);
        UserInfo info = userService.updatePreferences(id, request.getCategories(), request.getLocalArea(), request.getPreferredLanguage());
        if (info.getLocalArea() != null) {
            externalNewsService.syncLocalArea(info.getLocalArea(), info.getPreferredLanguage());
        }
        externalNewsService.syncLanguage(info.getPreferredLanguage());
        return info;
    }
}
