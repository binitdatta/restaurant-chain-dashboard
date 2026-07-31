package com.rcm.dashboard.repository;

import com.rcm.dashboard.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long>, JpaSpecificationExecutor<CustomerOrder> {

    @Query("""
            select oi.menuItem.name as itemName, sum(oi.quantity) as totalQty, sum(oi.lineTotal) as totalRevenue
            from OrderItem oi
            where oi.order.orderTime between :start and :end
            and oi.order.status = com.rcm.dashboard.entity.enums.OrderStatus.COMPLETED
            group by oi.menuItem.name
            order by totalRevenue desc
            """)
    List<TopMenuItemProjection> findTopMenuItems(@Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end);

    interface TopMenuItemProjection {
        String getItemName();
        Long getTotalQty();
        java.math.BigDecimal getTotalRevenue();
    }
}
