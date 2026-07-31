package com.rcm.dashboard.service.impl;

import com.rcm.dashboard.dto.response.DashboardSummaryResponse;
import com.rcm.dashboard.repository.CustomerOrderRepository;
import com.rcm.dashboard.repository.DailySalesSummaryRepository;
import com.rcm.dashboard.repository.InventoryItemRepository;
import com.rcm.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final int TOP_N = 10;

    private final DailySalesSummaryRepository dailySalesSummaryRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final InventoryItemRepository inventoryItemRepository;

    @Override
    public DashboardSummaryResponse getSummary(LocalDate startDate, LocalDate endDate) {

        List<DailySalesSummaryRepository.DailyTotalsProjection> dailyTotals =
                dailySalesSummaryRepository.findDailyTotals(startDate, endDate);

        List<DashboardSummaryResponse.DailyTrendPoint> revenueTrend = dailyTotals.stream()
                .map(d -> DashboardSummaryResponse.DailyTrendPoint.builder()
                        .date(d.getBusinessDate().format(DATE_FMT))
                        .revenue(nullSafe(d.getTotalRevenue()))
                        .orders(d.getTotalOrders() == null ? 0L : d.getTotalOrders())
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalRevenue = revenueTrend.stream()
                .map(DashboardSummaryResponse.DailyTrendPoint::getRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = revenueTrend.stream()
                .mapToLong(DashboardSummaryResponse.DailyTrendPoint::getOrders)
                .sum();

        BigDecimal avgTicket = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<DashboardSummaryResponse.RegionRevenuePoint> revenueByRegion =
                dailySalesSummaryRepository.findRevenueByRegion(startDate, endDate).stream()
                        .map(r -> DashboardSummaryResponse.RegionRevenuePoint.builder()
                                .regionName(r.getRegionName())
                                .revenue(nullSafe(r.getTotalRevenue()))
                                .build())
                        .collect(Collectors.toList());

        List<DashboardSummaryResponse.RestaurantPerformancePoint> topRestaurants =
                dailySalesSummaryRepository.findRestaurantPerformance(startDate, endDate).stream()
                        .limit(TOP_N)
                        .map(r -> DashboardSummaryResponse.RestaurantPerformancePoint.builder()
                                .restaurantId(r.getRestaurantId())
                                .restaurantName(r.getRestaurantName())
                                .regionName(r.getRegionName())
                                .revenue(nullSafe(r.getTotalRevenue()))
                                .orders(r.getTotalOrders() == null ? 0L : r.getTotalOrders())
                                .avgTicket(nullSafe(r.getAvgTicket()))
                                .build())
                        .collect(Collectors.toList());

        LocalDateTime start = LocalDateTime.of(startDate, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(endDate, LocalTime.MAX);
        List<DashboardSummaryResponse.TopMenuItemPoint> topMenuItems =
                customerOrderRepository.findTopMenuItems(start, end).stream()
                        .limit(TOP_N)
                        .map(m -> DashboardSummaryResponse.TopMenuItemPoint.builder()
                                .itemName(m.getItemName())
                                .quantitySold(m.getTotalQty())
                                .revenue(nullSafe(m.getTotalRevenue()))
                                .build())
                        .collect(Collectors.toList());

        long lowInventoryCount = inventoryItemRepository.findAllBelowReorderThreshold().size();

        return DashboardSummaryResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .avgTicket(avgTicket)
                .lowInventoryCount(lowInventoryCount)
                .revenueTrend(revenueTrend)
                .revenueByRegion(revenueByRegion)
                .topRestaurants(topRestaurants)
                .topMenuItems(topMenuItems)
                .build();
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
