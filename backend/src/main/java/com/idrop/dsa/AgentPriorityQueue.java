package com.idrop.dsa;

import com.idrop.entity.DeliveryAgent;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class AgentPriorityQueue {
    public Optional<DeliveryAgent> bestAgent(List<DeliveryAgent> agents, double pickupLat, double pickupLng) {
        PriorityQueue<DeliveryAgent> queue = new PriorityQueue<>(Comparator
                .comparingInt(DeliveryAgent::getActiveOrders)
                .thenComparingDouble(a -> distance(a.getCurrentLat(), a.getCurrentLng(), pickupLat, pickupLng))
                .thenComparing(Comparator.comparingDouble(DeliveryAgent::getRating).reversed()));
        queue.addAll(agents);
        return Optional.ofNullable(queue.poll());
    }

    private double distance(double aLat, double aLng, double bLat, double bLng) {
        double x = aLat - bLat;
        double y = aLng - bLng;
        return Math.sqrt(x * x + y * y);
    }
}
