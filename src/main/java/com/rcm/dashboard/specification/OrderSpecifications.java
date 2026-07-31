package com.rcm.dashboard.specification;

import com.rcm.dashboard.dto.search.OrderSearchCriteria;
import com.rcm.dashboard.entity.CustomerOrder;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<CustomerOrder> fromCriteria(OrderSearchCriteria criteria) {
        return Specification
                .where(orderNumberContains(criteria.getOrderNumber()))
                .and(restaurantEquals(criteria.getRestaurantId()))
                .and(orderTypeEquals(criteria.getOrderType()))
                .and(statusEquals(criteria.getStatus()))
                .and(paymentMethodEquals(criteria.getPaymentMethod()))
                .and(orderTimeFrom(criteria.getStartDate()))
                .and(orderTimeTo(criteria.getEndDate()))
                .and(customerNameContains(criteria.getCustomerName()));
    }

    private static Specification<CustomerOrder> orderNumberContains(String orderNumber) {
        if (!StringUtils.hasText(orderNumber)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("orderNumber")), "%" + orderNumber.toLowerCase() + "%");
    }

    private static Specification<CustomerOrder> restaurantEquals(Long restaurantId) {
        if (restaurantId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("restaurant").get("id"), restaurantId);
    }

    private static Specification<CustomerOrder> orderTypeEquals(com.rcm.dashboard.entity.enums.OrderType type) {
        if (type == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("orderType"), type);
    }

    private static Specification<CustomerOrder> statusEquals(com.rcm.dashboard.entity.enums.OrderStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<CustomerOrder> paymentMethodEquals(com.rcm.dashboard.entity.enums.PaymentMethod method) {
        if (method == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("paymentMethod"), method);
    }

    private static Specification<CustomerOrder> orderTimeFrom(java.time.LocalDate startDate) {
        if (startDate == null) {
            return null;
        }
        LocalDateTime start = LocalDateTime.of(startDate, LocalTime.MIN);
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("orderTime"), start);
    }

    private static Specification<CustomerOrder> orderTimeTo(java.time.LocalDate endDate) {
        if (endDate == null) {
            return null;
        }
        LocalDateTime end = LocalDateTime.of(endDate, LocalTime.MAX);
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("orderTime"), end);
    }

    private static Specification<CustomerOrder> customerNameContains(String customerName) {
        if (!StringUtils.hasText(customerName)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("customerName")), "%" + customerName.toLowerCase() + "%");
    }
}
