package com.zhimian.resume.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.resume.dto.ResumeDetailVO;
import com.zhimian.resume.dto.ResumeUpdateRequest;
import com.zhimian.resume.dto.ResumeVO;
import com.zhimian.resume.service.ResumeService;
import com.zhimian.security.UserContext;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping
    public ApiResponse<List<ResumeVO>> list() {
        return ApiResponse.ok(resumeService.list(UserContext.requireUserId()));
    }

    @PostMapping("/upload")
    public ApiResponse<ResumeVO> upload(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "title", required = false) String title) {
        return ApiResponse.ok(resumeService.upload(UserContext.requireUserId(), file, title));
    }

    @GetMapping("/{id}")
    public ApiResponse<ResumeDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(resumeService.detail(UserContext.requireUserId(), id));
    }

    @PutMapping("/{id}")
    public ApiResponse<ResumeDetailVO> update(@PathVariable Long id,
                                              @RequestBody ResumeUpdateRequest req) {
        return ApiResponse.ok(resumeService.update(UserContext.requireUserId(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        resumeService.delete(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}/default")
    public ApiResponse<Void> setDefault(@PathVariable Long id) {
        resumeService.setDefault(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }

    @GetMapping("/{id}/status")
    public ApiResponse<Map<String, Object>> status(@PathVariable Long id) {
        return ApiResponse.ok(resumeService.status(UserContext.requireUserId(), id));
    }

    @PostMapping("/{id}/retry-parse")
    public ApiResponse<Void> retryParse(@PathVariable Long id) {
        resumeService.retryParse(UserContext.requireUserId(), id);
        return ApiResponse.ok();
    }
}