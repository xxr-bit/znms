package com.zhimian.admin.controller;

import com.zhimian.admin.service.AdminConfigService;
import com.zhimian.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
public class AdminConfigController {

    private final AdminConfigService configService;

    public AdminConfigController(AdminConfigService configService) {
        this.configService = configService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(configService.list());
    }

    @SuppressWarnings("unchecked")
    @PutMapping
    public ApiResponse<List<Map<String, Object>>> update(@RequestBody Map<String, Object> body) {
        Object items = body.get("items");
        if (!(items instanceof List<?>)) {
            return ApiResponse.error(1001, "items 必须是数组");
        }
        return ApiResponse.ok(configService.update((List<Map<String, String>>) items));
    }
}