package com.idrop.controller;

import com.idrop.dto.*;
import com.idrop.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {
    private final AgentService agentService;
    private final OrderService orderService;
    @GetMapping("/orders") public List<OrderResponse> orders(Authentication auth) { return orderService.agentOrders(auth.getName()); }
    @PutMapping("/location") public AgentResponse location(@Valid @RequestBody UpdateLocationRequest request, Authentication auth) { return agentService.updateLocation(auth.getName(), request); }
}
