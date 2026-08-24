package com.idrop.dto;

public record IncidentAlertResponse(
        String severity,
        String alertType,
        String message,
        String recommendation,
        double riskScore) { }
