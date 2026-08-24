package com.idrop.controller;

import com.idrop.dto.EnterpriseAnalyticsResponse;
import com.idrop.service.EnterpriseAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final EnterpriseAnalyticsService analyticsService;

    @GetMapping
    public EnterpriseAnalyticsResponse dashboard() {
        return analyticsService.dashboard();
    }
}
