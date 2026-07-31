package com.rcm.dashboard.controller.api;

import com.rcm.dashboard.dto.response.OrderResponse;
import com.rcm.dashboard.dto.search.OrderSearchCriteria;
import com.rcm.dashboard.entity.enums.OrderStatus;
import com.rcm.dashboard.entity.enums.OrderType;
import com.rcm.dashboard.entity.enums.PaymentMethod;
import com.rcm.dashboard.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderApiController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<Page<OrderResponse>> search(
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) OrderType orderType,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String customerName,
            @PageableDefault(size = 25, sort = "orderTime", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {

        OrderSearchCriteria criteria = OrderSearchCriteria.builder()
                .orderNumber(orderNumber).restaurantId(restaurantId).orderType(orderType)
                .status(status).paymentMethod(paymentMethod)
                .startDate(startDate).endDate(endDate).customerName(customerName)
                .build();

        return ResponseEntity.ok(orderService.search(criteria, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }
}
