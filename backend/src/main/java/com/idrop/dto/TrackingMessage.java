package com.idrop.dto;

import java.time.Instant;

public record TrackingMessage(String orderNumber, String status, String message, Integer remainingEtaMinutes, Double agentLat, Double agentLng, Instant eventTime) { }
