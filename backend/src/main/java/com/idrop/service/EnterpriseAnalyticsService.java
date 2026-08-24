package com.idrop.service;

import com.idrop.dto.EnterpriseAnalyticsResponse;
import com.idrop.entity.OrderStatus;
import com.idrop.repository.DeliveryAgentRepository;
import com.idrop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EnterpriseAnalyticsService {
    private final OrderRepository orderRepository;
    private final DeliveryAgentRepository agentRepository;

    public EnterpriseAnalyticsResponse dashboard() {
        var orders = orderRepository.findAll();
        long completed = orders.stream().filter(order -> order.getStatus() == OrderStatus.DELIVERED).count();
        long failed = orders.stream().filter(order -> order.getStatus() == OrderStatus.CANCELLED).count();
        long delayed = orders.stream()
                .filter(order -> order.getActualDeliveryMinutes() != null)
                .filter(order -> order.getActualDeliveryMinutes() > order.getPredictedEtaMinutes())
                .count();
        double avgDelivery = orders.stream()
                .filter(order -> order.getActualDeliveryMinutes() != null)
                .mapToInt(order -> order.getActualDeliveryMinutes())
                .average().orElse(0);
        var workload = agentRepository.findAll().stream()
                .map(agent -> new EnterpriseAnalyticsResponse.RiderWorkload(
                        agent.getUser().getName(), agent.getActiveOrders(), agent.getCompletedOrders(), agent.getRating()))
                .toList();
        List<String> warnings = new ArrayList<>();
        if (delayed > 0) warnings.add("Delay risk rising across active deliveries.");
        if (workload.stream().anyMatch(rider -> rider.activeOrders() >= 4)) warnings.add("Rider overload detected.");
        double efficiency = orders.isEmpty() ? 100 : Math.max(0, 100 - (delayed * 100.0 / orders.size()));
        return new EnterpriseAnalyticsResponse(
                orders.size(),
                completed,
                delayed,
                agentRepository.findAll().stream().filter(agent -> agent.isAvailable()).count(),
                round(avgDelivery),
                round(efficiency),
                failed,
                workload,
                trend(orders.size()),
                warnings);
    }

    private List<EnterpriseAnalyticsResponse.TrendPoint> trend(long total) {
        return List.of(
                new EnterpriseAnalyticsResponse.TrendPoint(LocalDate.now().minusDays(2).toString(), Math.max(0, total - 3)),
                new EnterpriseAnalyticsResponse.TrendPoint(LocalDate.now().minusDays(1).toString(), Math.max(0, total - 1)),
                new EnterpriseAnalyticsResponse.TrendPoint(LocalDate.now().toString(), total));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
