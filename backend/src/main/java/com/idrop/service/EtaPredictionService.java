package com.idrop.service;

import com.idrop.repository.PredictionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EtaPredictionService {
    private final PredictionRecordRepository predictionRepository;

    public Prediction predict(double distanceKm, long activeOrders) {
        double baseMinutes = 8 + (distanceKm * 4.2);
        double demandPenalty = activeOrders > 8 ? 12 : activeOrders > 4 ? 6 : 0;
        double learnedCorrection = Math.max(-8, Math.min(8, predictionRepository.averagePredictionError() * 0.25));
        int eta = (int) Math.max(10, Math.round(baseMinutes + demandPenalty + learnedCorrection));
        String reason = activeOrders > 8 ? "High demand" : distanceKm > 8 ? "Traffic delay" : "Normal conditions";
        return new Prediction(eta, reason);
    }

    public record Prediction(int minutes, String reason) { }
}
