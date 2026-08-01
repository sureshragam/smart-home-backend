package com.suresh.smarthome.integration.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.suresh.smarthome.dashboard.dto.response.EnvironmentResponse;
import com.suresh.smarthome.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
public class IntegrationController {

    private final DashboardService dashboardService;

    @GetMapping("/environment")
    public EnvironmentResponse getEnvironment() {
        return dashboardService.getEnvironmentSummary();
    }
}