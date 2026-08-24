package com.idrop.dto;

public record EtaPredictionRequest(
        double distanceKm,
        int riderWorkload,
        double trafficFactor,
        double weatherFactor,
        int historicalAverageMinutes) { }
