package com.way2news.security;

import com.way2news.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Small helper to read the logged-in account inside controllers / services. */
public final class CurrentUser {

    private CurrentUser() { }

    /** @return the logged-in account or null when nobody is logged in */
    public static AppPrincipal get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof AppPrincipal) {
            return (AppPrincipal) authentication.getPrincipal();
        }
        return null;
    }

    public static AppPrincipal require() {
        AppPrincipal principal = get();
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in to continue");
        }
        return principal;
    }

    /** A user may only touch his own data; admins may touch everything. */
    public static AppPrincipal requireSelfOrAdmin(String userId) {
        AppPrincipal principal = require();
        if (!principal.isAdmin() && !principal.getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only access your own data");
        }
        return principal;
    }

    /** Only normal users have a personal feed / reading history. */
    public static AppPrincipal requireUser() {
        AppPrincipal principal = require();
        if (principal.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin accounts do not have a personal reading history");
        }
        return principal;
    }
}
