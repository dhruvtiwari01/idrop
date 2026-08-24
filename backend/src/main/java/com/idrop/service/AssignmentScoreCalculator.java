package com.idrop.service;

import com.idrop.dto.AssignmentDecisionResponse;
import com.idrop.entity.DeliveryAgent;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;

@Service
public class AssignmentScoreCalculator {

    public AssignmentDecisionResponse selectBest(List<DeliveryAgent> riders, double pickupLat, double pickupLng) {
        return riders.stream()
                .map(rider -> score(rider, pickupLat, pickupLng))
                .max(Comparator.comparingDouble(AssignmentDecisionResponse::assignmentScore))
                .orElse(new AssignmentDecisionResponse(null, "No rider available", 0,
                        "No available rider matched the assignment constraints.",
                        "Increase rider supply or reduce active load.", 0, 0, 0, 0));
    }

    public AssignmentDecisionResponse score(DeliveryAgent rider, double pickupLat, double pickupLng) {
        double distance = distance(rider.getCurrentLat(), rider.getCurrentLng(), pickupLat, pickupLng);
        double distanceScore = Math.max(0, 100 - distance * 18);
        double workloadScore = Math.max(0, 100 - rider.getActiveOrders() * 22);
        double fatigueScore = rider.getActiveOrders() >= 4 ? 30 : 100 - rider.getActiveOrders() * 12;
        double trustScore = Math.min(100, rider.getRating() * 20);
        double finalScore = distanceScore * .35 + workloadScore * .25 + fatigueScore * .20 + trustScore * .20;
        String explanation = "Selected using proximity, workload, fatigue, and trust score.";
        String reason = finalScore > 80 ? "Nearest trusted rider with healthy workload."
                : finalScore > 55 ? "Balanced assignment under current demand."
                : "Risky assignment; rider pool is under pressure.";
        return new AssignmentDecisionResponse(
                rider.getId(),
                rider.getUser().getName(),
                round(finalScore),
                explanation,
                reason,
                round(distanceScore),
                round(workloadScore),
                round(fatigueScore),
                round(trustScore));
    }

    private double distance(double aLat, double aLng, double bLat, double bLng) {
        double x = aLat - bLat;
        double y = aLng - bLng;
        return Math.sqrt(x * x + y * y) * 111;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
