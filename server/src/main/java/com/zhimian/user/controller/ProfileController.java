package com.zhimian.user.controller;

import com.zhimian.common.ApiResponse;
import com.zhimian.security.UserContext;
import com.zhimian.user.entity.SeekerPrivacy;
import com.zhimian.user.entity.SeekerProfile;
import com.zhimian.user.service.ProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public ApiResponse<SeekerProfile> getProfile() {
        return ApiResponse.ok(profileService.getProfile(UserContext.requireUserId()));
    }

    @PutMapping("/profile")
    public ApiResponse<SeekerProfile> updateProfile(@RequestBody SeekerProfile req) {
        return ApiResponse.ok(profileService.updateProfile(UserContext.requireUserId(), req));
    }

    @GetMapping("/privacy")
    public ApiResponse<SeekerPrivacy> getPrivacy() {
        return ApiResponse.ok(profileService.getPrivacy(UserContext.requireUserId()));
    }

    @PutMapping("/privacy")
    public ApiResponse<SeekerPrivacy> updatePrivacy(@RequestBody SeekerPrivacy req) {
        return ApiResponse.ok(profileService.updatePrivacy(UserContext.requireUserId(), req));
    }
}