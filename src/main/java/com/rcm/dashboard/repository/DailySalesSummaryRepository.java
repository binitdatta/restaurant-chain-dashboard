package com.rcm.dashboard.repository;

import com.rcm.dashboard.entity.DailySalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DailySalesSummaryRepository extends JpaRepository<DailySalesSummary, Long> {

    List<DailySalesSummary> findByBusinessDateBetweenOrderByBusinessDateAsc(LocalDate start, LocalDate end);

    List<DailySalesSummary> findByRestaurantIdAndBusinessDateBetweenOrderByBusinessDateAsc(
            Long restaurantId, LocalDate start, LocalDate end);

    @Query("""
            select s.businessDate as businessDate, sum(s.grossRevenue) as totalRevenue, sum(s.totalOrders) as totalOrders
            from DailySalesSummary s
            where s.businessDate between :start and :end
            group by s.businessDate
            order by s.businessDate asc
            """)
    List<DailyTotalsProjection> findDailyTotals(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
            select s.restaurant.id as restaurantId, s.restaurant.name as restaurantName,
                   s.restaurant.region.name as regionName,
                   sum(s.grossRevenue) as totalRevenue, sum(s.totalOrders) as totalOrders,
                   avg(s.avgTicket) as avgTicket
            from DailySalesSummary s
            where s.businessDate between :start and :end
            group by s.restaurant.id, s.restaurant.name, s.restaurant.region.name
            order by totalRevenue desc
            """)
    List<RestaurantPerformanceProjection> findRestaurantPerformance(@Param("start") LocalDate start,
                                                                     @Param("end") LocalDate end);

    @Query("""
            select s.restaurant.region.name as regionName, sum(s.grossRevenue) as totalRevenue
            from DailySalesSummary s
            where s.businessDate between :start and :end
            group by s.restaurant.region.name
            order by totalRevenue desc
            """)
    List<RegionRevenueProjection> findRevenueByRegion(@Param("start") LocalDate start, @Param("end") LocalDate end);

    interface DailyTotalsProjection {
        LocalDate getBusinessDate();
        BigDecimal getTotalRevenue();
        Long getTotalOrders();
    }

    interface RestaurantPerformanceProjection {
        Long getRestaurantId();
        String getRestaurantName();
        String getRegionName();
        BigDecimal getTotalRevenue();
        Long getTotalOrders();
        BigDecimal getAvgTicket();
    }

    interface RegionRevenueProjection {
        String getRegionName();
        BigDecimal getTotalRevenue();
    }
}
