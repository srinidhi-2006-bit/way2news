package com.way2news.controller;

import com.way2news.dto.ArticleResponse;
import com.way2news.exception.ApiException;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.CategoryService;
import com.way2news.service.NewsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Serves the JSP pages. The pages load their data from the REST APIs with JavaScript. */
@Controller
public class PageController {

    private final CategoryService categoryService;
    private final NewsService newsService;

    public PageController(CategoryService categoryService, NewsService newsService) {
        this.categoryService = categoryService;
        this.newsService = newsService;
    }

    // ---------------------------------------------------------------- public pages
    @GetMapping("/")
    public String home(Model model) {
        page(model, "Latest news", "home");
        model.addAttribute("categories", categoryService.findAll());
        return "index";
    }

    @GetMapping("/login")
    public String login(Model model) {
        AppPrincipal principal = CurrentUser.get();
        if (principal != null) {
            return principal.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/feed";
        }
        page(model, "Login", "login");
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        if (CurrentUser.get() != null) {
            return "redirect:/";
        }
        page(model, "Create account", "register");
        model.addAttribute("categories", categoryService.findAll());
        return "register";
    }

    @GetMapping("/article/{id}")
    public String article(@PathVariable("id") String id, Model model) {
        ArticleResponse article = newsService.get(id);
        page(model, article.getTitle(), "article");
        model.addAttribute("article", article);
        return "article";
    }

    // ---------------------------------------------------------------- logged-in user pages
    @GetMapping("/feed")
    public String feed(Model model) {
        if (isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        page(model, "My feed", "feed");
        return "feed";
    }

    @GetMapping("/preferences")
    public String preferences(Model model) {
        if (isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        page(model, "My categories", "preferences");
        return "preferences";
    }

    @GetMapping("/bookmarks")
    public String bookmarks(Model model) {
        if (isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        page(model, "Saved articles", "bookmarks");
        return "bookmarks";
    }

    @GetMapping("/history")
    public String history(Model model) {
        if (isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        page(model, "Reading history", "history");
        return "history";
    }

    // ---------------------------------------------------------------- admin pages (SecurityConfig: ROLE_ADMIN only)
    @GetMapping("/admin")
    public String adminHome() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        page(model, "Admin dashboard", "admin-dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/admin/articles")
    public String adminArticles(Model model) {
        page(model, "Manage news", "admin-articles");
        model.addAttribute("categories", categoryService.findAll());
        return "admin/articles";
    }

    // ---------------------------------------------------------------- errors
    @ExceptionHandler(ApiException.class)
    public String handleApiException(ApiException ex, Model model, HttpServletResponse response) {
        response.setStatus(ex.getStatus().value());
        model.addAttribute("pageTitle", "Oops");
        model.addAttribute("pageId", "error");
        model.addAttribute("status", ex.getStatus().value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    private void page(Model model, String title, String id) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageId", id);
    }

    private boolean isAdmin() {
        AppPrincipal principal = CurrentUser.get();
        return principal != null && principal.isAdmin();
    }
}
