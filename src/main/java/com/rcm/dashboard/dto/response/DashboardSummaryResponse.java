package com.rcm.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Aggregate payload consumed by the Chart.js-powered sales dashboard screen.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalRevenue;
    private Long totalOrders;
    private BigDecimal avgTicket;
    private long lowInventoryCount;

    private List<DailyTrendPoint> revenueTrend;
    private List<RegionRevenuePoint> revenueByRegion;
    private List<RestaurantPerformancePoint> topRestaurants;
    private List<TopMenuItemPoint> topMenuItems;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyTrendPoint {
        private String date;
        private BigDecimal revenue;
        private Long orders;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegionRevenuePoint {
        private String regionName;
        private BigDecimal revenue;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RestaurantPerformancePoint {
        private Long restaurantId;
        private String restaurantName;
        private String regionName;
        private BigDecimal revenue;
        private Long orders;
        private BigDecimal avgTicket;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopMenuItemPoint {
        private String itemName;
        private Long quantitySold;
        private BigDecimal revenue;
    }
}
