package com.idrop.controller;

import com.idrop.dto.*;
import com.idrop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final OrderService orderService;
    private final AgentService agentService;
    private final AdminService adminService;
    @GetMapping("/orders") public List<OrderResponse> orders() { return orderService.all(); }
    @GetMapping("/agents") public List<AgentResponse> agents() { return agentService.all(); }
    @GetMapping("/stats") public DashboardStats stats() { return adminService.stats(); }
}
