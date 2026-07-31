package com.rcm.dashboard.dto.search;

import com.rcm.dashboard.entity.enums.OrderStatus;
import com.rcm.dashboard.entity.enums.OrderType;
import com.rcm.dashboard.entity.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSearchCriteria {
    private String orderNumber;
    private Long restaurantId;
    private OrderType orderType;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private LocalDate startDate;
    private LocalDate endDate;
    private String customerName;
}
