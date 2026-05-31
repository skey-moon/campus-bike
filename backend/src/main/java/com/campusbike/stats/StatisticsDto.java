package com.campusbike.stats;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsDto {
    private long totalBikes;
    private long availableBikes;
    private long rentedBikes;
    private long maintenanceBikes;
    private long totalOrders;
    private long activeOrders;
    private long completedOrders;
    private long pendingMaintenances;
    private BigDecimal revenueToday;
    private BigDecimal revenueThisWeek;
    private BigDecimal revenueTotal;
    private long totalUsers;
}
