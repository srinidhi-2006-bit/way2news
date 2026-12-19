package com.way2news.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class PreferenceRequest {

    @NotNull(message = "categories is required")
    private List<String> categories;

    @Size(max = 80, message = "Local area must be at most 80 characters")
    private String localArea;

    @Size(max = 30, message = "Language must be at most 30 characters")
    private String preferredLanguage;

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
    public String getLocalArea() { return localArea; }
    public void setLocalArea(String localArea) { this.localArea = localArea; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
