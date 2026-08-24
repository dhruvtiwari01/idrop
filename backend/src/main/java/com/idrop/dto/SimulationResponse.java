package com.idrop.dto;

public record SimulationResponse(
        int simulatedOrders,
        int estimatedDelayedOrders,
        double bottleneckScore,
        String bottleneckReason,
        String recommendation) { }
