package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.DashboardResponse;
import com.mediqueue.mediqueue_backend.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;

    }

    @GetMapping("/live")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public DashboardResponse getLiveDashboard()
    {
        return dashboardService.getLiveStats();
    }
}
