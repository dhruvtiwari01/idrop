package com.idrop.dto;

import java.util.List;

public record EnterpriseAnalyticsResponse(
        long totalOrders,
        long completedDeliveries,
        long delayedDeliveries,
        long activeRiders,
        double averageDeliveryTimeMinutes,
        double assignmentEfficiency,
        long failedDeliveries,
        List<RiderWorkload> riderWorkload,
        List<TrendPoint> orderTrends,
        List<String> dashboardWarnings) {

    public record RiderWorkload(String riderName, int activeOrders, int completedOrders, double trustScore) { }
    public record TrendPoint(String label, long orders) { }
}
