package com.idrop.dto;

public record EtaPredictionResponse(
        int predictedEtaMinutes,
        double confidenceScore,
        String delayRisk,
        String explanation) { }
