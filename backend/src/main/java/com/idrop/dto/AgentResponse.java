package com.idrop.dto;

public record AgentResponse(Long id, String name, boolean available, int activeOrders, int completedOrders, double rating, double lat, double lng) { }
