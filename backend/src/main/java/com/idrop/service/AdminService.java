package com.idrop.service;

import com.idrop.dto.DashboardStats;
import com.idrop.entity.OrderStatus;
import com.idrop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final OrderRepository orderRepository;
    private final DeliveryAgentRepository agentRepository;
    private final OrderService orderService;
    public DashboardStats stats() {
        long total = orderRepository.count();
        long delivered = orderRepository.findAll().stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();
        return new DashboardStats(total, orderService.activeOrderCount(), delivered, agentRepository.count());
    }
}
