package com.way2news.dto;

import java.util.ArrayList;
import java.util.List;

/** Safe (no password) view of a logged-in account. role is "USER" or "ADMIN". */
public class UserInfo {

    private final String id;
    private final String name;
    private final String email;
    private final String role;
    private final String localArea;
    private final String preferredLanguage;
    private final List<String> preferredCategories;

    public UserInfo(String id, String name, String email, String role, List<String> preferredCategories) {
        this(id, name, email, role, null, "English", preferredCategories);
    }

    public UserInfo(String id, String name, String email, String role, String localArea, String preferredLanguage, List<String> preferredCategories) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.localArea = localArea;
        this.preferredLanguage = (preferredLanguage == null || preferredLanguage.isBlank()) ? "English" : preferredLanguage;
        this.preferredCategories = preferredCategories == null ? new ArrayList<>() : preferredCategories;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getLocalArea() { return localArea; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public List<String> getPreferredCategories() { return preferredCategories; }
}
