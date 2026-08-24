package com.idrop.controller;

import com.idrop.dto.*;
import com.idrop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    @PostMapping public OrderResponse create(@Valid @RequestBody CreateOrderRequest request, Authentication auth) { return orderService.create(request, auth.getName()); }
    @GetMapping public List<OrderResponse> mine(Authentication auth) { return orderService.mine(auth.getName()); }
    @GetMapping("/{id}") public OrderResponse get(@PathVariable Long id) { return orderService.get(id); }
    @PutMapping("/{id}/status") public OrderResponse status(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request, Authentication auth) { return orderService.updateStatus(id, request, auth.getName()); }
}
