package com.idrop.service;

import com.idrop.dto.*;
import org.springframework.stereotype.Service;

@Service
public class AiEtaPredictionService {
    public EtaPredictionResponse predict(EtaPredictionRequest request) {
        double base = request.distanceKm() * 4.4 + 8;
        double workloadPenalty = request.riderWorkload() * 3.2;
        double trafficPenalty = request.trafficFactor() * 7;
        double weatherPenalty = request.weatherFactor() * 5;
        double historicalCorrection = request.historicalAverageMinutes() <= 0 ? 0 : request.historicalAverageMinutes() * .18;
        int eta = (int) Math.max(8, Math.round(base + workloadPenalty + trafficPenalty + weatherPenalty + historicalCorrection));
        double riskScore = Math.min(100, request.trafficFactor() * 35 + request.weatherFactor() * 25 + request.riderWorkload() * 9);
        String risk = riskScore > 70 ? "HIGH" : riskScore > 40 ? "MEDIUM" : "LOW";
        double confidence = Math.max(55, 96 - riskScore * .35);
        String explanation = "ETA calculated from distance, rider workload, traffic, weather, and historical delivery time.";
        return new EtaPredictionResponse(eta, round(confidence), risk, explanation);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
