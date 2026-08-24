package com.idrop.service;

import com.idrop.dto.IncidentAlertResponse;
import com.idrop.entity.OrderStatus;
import com.idrop.repository.DeliveryAgentRepository;
import com.idrop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentPredictionService {
    private final OrderRepository orderRepository;
    private final DeliveryAgentRepository agentRepository;

    public List<IncidentAlertResponse> detect() {
        List<IncidentAlertResponse> alerts = new ArrayList<>();
        agentRepository.findAll().stream()
                .filter(agent -> agent.getActiveOrders() >= 4)
                .forEach(agent -> alerts.add(new IncidentAlertResponse("HIGH", "RIDER_OVERLOAD",
                        agent.getUser().getName() + " is carrying too many active orders.",
                        "Pause new assignments for this rider.", 86)));
        long active = orderRepository.countByStatusIn(List.of(OrderStatus.PENDING, OrderStatus.ASSIGNED, OrderStatus.PICKED_UP, OrderStatus.IN_TRANSIT));
        if (active > agentRepository.count() * 3) {
            alerts.add(new IncidentAlertResponse("MEDIUM", "ORDER_SPIKE",
                    "Active order volume is above rider capacity.",
                    "Enable surge routing and notify standby riders.", 68));
        }
        return alerts;
    }
}
