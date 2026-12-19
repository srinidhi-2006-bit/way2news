package com.way2news.controller;

import com.way2news.dto.ArticleResponse;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.BookmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** GET /api/bookmarks/{userId}, GET /api/bookmarks/{userId}/ids, POST /api/bookmarks/{articleId}, DELETE /api/bookmarks/{articleId} */
@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @GetMapping("/{userId}")
    public List<ArticleResponse> list(@PathVariable("userId") String userId) {
        CurrentUser.requireSelfOrAdmin(userId);
        return bookmarkService.listSaved(userId);
    }

    @GetMapping("/{userId}/ids")
    public List<String> ids(@PathVariable("userId") String userId) {
        CurrentUser.requireSelfOrAdmin(userId);
        return bookmarkService.savedIds(userId);
    }

    @PostMapping("/{articleId}")
    public Map<String, Object> toggle(@PathVariable("articleId") String articleId) {
        AppPrincipal user = CurrentUser.requireUser();
        return bookmarkService.toggle(user.getId(), articleId);
    }

    @DeleteMapping("/{articleId}")
    public ResponseEntity<Void> remove(@PathVariable("articleId") String articleId) {
        AppPrincipal user = CurrentUser.requireUser();
        bookmarkService.remove(user.getId(), articleId);
        return ResponseEntity.noContent().build();
    }
}
