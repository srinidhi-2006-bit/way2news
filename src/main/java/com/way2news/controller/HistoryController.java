package com.way2news.controller;

import com.way2news.dto.HistoryRequest;
import com.way2news.dto.HistoryResponse;
import com.way2news.security.AppPrincipal;
import com.way2news.security.CurrentUser;
import com.way2news.service.HistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** POST /api/history, GET /api/history/{userId} */
@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @PostMapping
    public ResponseEntity<HistoryResponse> log(@Valid @RequestBody HistoryRequest request) {
        AppPrincipal user = CurrentUser.requireUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(historyService.log(user.getId(), request));
    }

    @GetMapping("/{userId}")
    public List<HistoryResponse> list(@PathVariable("userId") String userId) {
        CurrentUser.requireSelfOrAdmin(userId);
        return historyService.list(userId);
    }
}
