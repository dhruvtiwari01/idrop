package com.idrop.dto;

import java.math.BigDecimal;
import java.io.Serializable;
import java.time.Instant;

public record OrderResponse(
        Long id, String orderNumber, String customerName, String agentName,
        String pickupAddress, String dropAddress, String status, BigDecimal amount,
        int itemCount, double routeDistanceKm, int predictedEtaMinutes,
        Integer actualDeliveryMinutes, String explainabilityReason,
        Double agentLat, Double agentLng, Instant createdAt) implements Serializable { }
