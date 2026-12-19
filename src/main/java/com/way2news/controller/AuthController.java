package com.way2news.controller;

import com.way2news.dto.LoginRequest;
import com.way2news.dto.RegisterRequest;
import com.way2news.dto.UserInfo;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.ExternalNewsService;
import com.way2news.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UserService userService;
    private final ExternalNewsService externalNewsService;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          UserService userService,
                          ExternalNewsService externalNewsService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.userService = userService;
        this.externalNewsService = externalNewsService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserInfo> register(@Valid @RequestBody RegisterRequest request,
                                             HttpServletRequest httpRequest,
                                             HttpServletResponse httpResponse) {
        UserInfo info = userService.register(request);
        authenticate(request.getEmail(), request.getPassword(), httpRequest, httpResponse);
        externalNewsService.syncLocalArea(info.getLocalArea(), info.getPreferredLanguage());
        externalNewsService.syncLanguage(info.getPreferredLanguage());
        return ResponseEntity.status(HttpStatus.CREATED).body(info);
    }

    @PostMapping("/login")
    public UserInfo login(@Valid @RequestBody LoginRequest request,
                          HttpServletRequest httpRequest,
                          HttpServletResponse httpResponse) {
        Authentication authentication = authenticate(request.getEmail(), request.getPassword(), httpRequest, httpResponse);
        UserInfo info = userService.infoFor((AppPrincipal) authentication.getPrincipal());
        if (info.getLocalArea() != null) {
            externalNewsService.syncLocalArea(info.getLocalArea(), info.getPreferredLanguage());
        }
        externalNewsService.syncLanguage(info.getPreferredLanguage());
        return info;
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        Map<String, Object> body = new LinkedHashMap<>();
        AppPrincipal principal = CurrentUser.get();
        if (principal == null) {
            body.put("authenticated", false);
        } else {
            body.put("authenticated", true);
            body.put("user", userService.infoFor(principal));
        }
        return body;
    }

    private Authentication authenticate(String email, String password,
                                        HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email.trim().toLowerCase(), password));

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return authentication;
    }
}
