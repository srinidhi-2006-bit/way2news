package com.way2news.service;

import com.way2news.exception.ApiException;
import com.way2news.model.Category;
import com.way2news.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    /** Returns the stored (correctly cased) category name or throws 400 when the category does not exist. */
    public String canonical(String name) {
        if (name == null || name.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Category is required");
        }
        String wanted = name.trim();
        for (Category c : categoryRepository.findAll()) {
            if (c.getName().equalsIgnoreCase(wanted)) {
                return c.getName();
            }
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown category: " + wanted);
    }

    /** Validates a list of category names, removes duplicates and keeps the order. */
    public List<String> normalize(List<String> names) {
        Set<String> result = new LinkedHashSet<>();
        if (names != null) {
            for (String n : names) {
                if (n != null && !n.isBlank()) {
                    result.add(canonical(n));
                }
            }
        }
        return new ArrayList<>(result);
    }
}
