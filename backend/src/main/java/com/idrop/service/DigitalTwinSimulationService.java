package com.idrop.service;

import com.idrop.dto.*;
import org.springframework.stereotype.Service;

@Service
public class DigitalTwinSimulationService {
    public SimulationResponse simulate(SimulationRequest request) {
        double stress = request.fakeOrderCount() * .9
                + request.riderShortagePercent() * 1.4
                + request.trafficSpikeFactor() * 18
                + (request.heavyRain() ? 22 : 0);
        int delayed = (int) Math.round(Math.min(request.fakeOrderCount(), stress / 6));
        String reason = stress > 90 ? "Rider shortage and traffic spike create a severe bottleneck."
                : stress > 55 ? "Moderate bottleneck expected around dense pickup zones."
                : "System remains stable under simulated load.";
        String recommendation = stress > 90 ? "Open surge pool, cap assignments, and prioritize nearby riders."
                : "Monitor active riders and reroute delayed deliveries.";
        return new SimulationResponse(request.fakeOrderCount(), delayed, round(stress), reason, recommendation);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
