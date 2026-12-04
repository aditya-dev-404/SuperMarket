package com.aditya.supermarket.dashboard.controller;

import com.aditya.supermarket.dashboard.dto.AdminDashboardResponse;
import com.aditya.supermarket.dashboard.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin dashboard. Access is limited to ADMIN by the /api/v1/admin/** rule in SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping
    public AdminDashboardResponse dashboard() {
        return dashboardService.dashboard();
    }
}
