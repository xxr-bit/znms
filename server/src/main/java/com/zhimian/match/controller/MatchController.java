package com.zhimian.match.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.match.dto.MatchRequest;
import com.zhimian.match.dto.MatchResultVO;
import com.zhimian.match.service.MatchService;
import com.zhimian.security.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    public ApiResponse<MatchResultVO> create(@Valid @RequestBody MatchRequest req) {
        return ApiResponse.ok(matchService.create(UserContext.requireUserId(), req));
    }

    @GetMapping("/{id}")
    public ApiResponse<MatchResultVO> get(@PathVariable Long id) {
        return ApiResponse.ok(matchService.get(UserContext.requireUserId(), id));
    }
}