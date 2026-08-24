package com.idrop.dto;

public record SimulationRequest(
        int fakeOrderCount,
        int riderShortagePercent,
        double trafficSpikeFactor,
        boolean heavyRain) { }
