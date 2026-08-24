package com.idrop.service;

import com.idrop.dto.GamificationResponse;
import com.idrop.entity.DeliveryAgent;
import com.idrop.exception.AppException;
import com.idrop.repository.DeliveryAgentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GamificationService {
    private final DeliveryAgentRepository agentRepository;

    public GamificationResponse profile(Long riderId) {
        DeliveryAgent rider = agentRepository.findById(riderId)
                .orElseThrow(() -> new AppException("Rider not found", HttpStatus.NOT_FOUND));
        int points = rider.getCompletedOrders() * 12 + (int) Math.round(rider.getRating() * 20);
        String level = points > 900 ? "Diamond" : points > 500 ? "Gold" : points > 250 ? "Silver" : "Bronze";
        String badge = rider.getRating() >= 4.8 ? "Trust Magnet" : rider.getCompletedOrders() > 50 ? "Marathon Rider" : "Rising Star";
        String next = points > 900 ? "Maintain Diamond streak" : "Complete " + Math.max(1, (500 - points) / 12) + " more deliveries";
        return new GamificationResponse(rider.getId(), level, points, badge, next);
    }
}
