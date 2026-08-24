package com.idrop.dto;

public record GamificationResponse(
        Long riderId,
        String level,
        int points,
        String badge,
        String nextMilestone) { }
