package com.rcm.dashboard.mapper;

import com.rcm.dashboard.dto.response.OrderResponse;
import com.rcm.dashboard.entity.CustomerOrder;
import com.rcm.dashboard.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse toResponse(CustomerOrder order) {
        return toResponse(order, true);
    }

    public OrderResponse toSummaryResponse(CustomerOrder order) {
        return toResponse(order, false);
    }

    private OrderResponse toResponse(CustomerOrder order, boolean includeItems) {
        if (order == null) {
            return null;
        }
        List<OrderResponse.OrderItemResponse> items = Collections.emptyList();
        if (includeItems && order.getItems() != null) {
            items = order.getItems().stream()
                    .map(this::toItemResponse)
                    .collect(Collectors.toList());
        }
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .restaurantId(order.getRestaurant() != null ? order.getRestaurant().getId() : null)
                .restaurantName(order.getRestaurant() != null ? order.getRestaurant().getName() : null)
                .orderType(order.getOrderType() != null ? order.getOrderType().name() : null)
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .orderTime(order.getOrderTime())
                .subtotalAmount(order.getSubtotalAmount())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null)
                .serverName(order.getServer() != null ? order.getServer().getFullName() : null)
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .items(items)
                .build();
    }

    private OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {
        return OrderResponse.OrderItemResponse.builder()
                .id(item.getId())
                .menuItemName(item.getMenuItem() != null ? item.getMenuItem().getName() : null)
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .lineTotal(item.getLineTotal())
                .specialInstructions(item.getSpecialInstructions())
                .build();
    }
}
