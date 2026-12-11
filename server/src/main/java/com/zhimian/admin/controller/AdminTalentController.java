package com.zhimian.admin.controller;

import com.zhimian.admin.dto.CandidateDetailVO;
import com.zhimian.admin.dto.CandidateSummaryVO;
import com.zhimian.admin.service.AdminTalentService;
import com.zhimian.common.ApiResponse;
import com.zhimian.common.PageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/talent")
public class AdminTalentController {

    private final AdminTalentService talentService;

    public AdminTalentController(AdminTalentService talentService) {
        this.talentService = talentService;
    }

    @GetMapping
    public ApiResponse<PageVO<CandidateSummaryVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String targetPosition,
            @RequestParam(required = false) BigDecimal yearsExpMin,
            @RequestParam(required = false) BigDecimal yearsExpMax,
            @RequestParam(required = false) String educationLevels,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) Integer matchMin,
            @RequestParam(required = false) Integer matchMax,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean onlyApplied,
            @RequestParam(required = false) Long jobId,
            @RequestParam(defaultValue = "match") String sort) {
        return ApiResponse.ok(talentService.list(targetPosition, yearsExpMin, yearsExpMax,
                educationLevels, skills, matchMin, matchMax, keyword, onlyApplied, jobId, sort,
                Math.max(page, 1), Math.min(Math.max(size, 1), 100)));
    }

    @GetMapping("/{seekerId}")
    public ApiResponse<CandidateDetailVO> detail(@PathVariable Long seekerId,
                                                 @RequestParam(required = false) Long jobId) {
        return ApiResponse.ok(talentService.detail(seekerId, jobId));
    }

    @PostMapping("/{seekerId}/match")
    public ApiResponse<CandidateDetailVO.RuleMatch> match(@PathVariable Long seekerId,
                                                          @RequestBody Map<String, Long> body) {
        return ApiResponse.ok(talentService.match(seekerId, body.get("jobId")));
    }
}