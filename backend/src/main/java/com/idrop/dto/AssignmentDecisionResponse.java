package com.idrop.dto;

public record AssignmentDecisionResponse(
        Long riderId,
        String riderName,
        double assignmentScore,
        String explanation,
        String optimizationReason,
        double distanceScore,
        double workloadScore,
        double fatigueScore,
        double trustScore) { }
