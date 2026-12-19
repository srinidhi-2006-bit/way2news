package com.way2news.controller;

import com.way2news.dto.UserInfo;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;

/** Makes "currentUser" available to every JSP page (used by the navigation bar). */
@ControllerAdvice(assignableTypes = PageController.class)
public class GlobalModelAttributes {

    private final com.way2news.service.UserService userService;

    public GlobalModelAttributes(com.way2news.service.UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("currentUser")
    public UserInfo currentUser() {
        AppPrincipal principal = CurrentUser.get();
        if (principal == null) {
            return null;
        }
        try {
            return userService.infoFor(principal);
        } catch (Exception e) {
            return new UserInfo(principal.getId(), principal.getName(), principal.getEmail(),
                    principal.isAdmin() ? "ADMIN" : "USER", null, "English", new ArrayList<>());
        }
    }
}
