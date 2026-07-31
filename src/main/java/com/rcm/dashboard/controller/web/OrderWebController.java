package com.rcm.dashboard.controller.web;

import com.rcm.dashboard.dto.response.OrderResponse;
import com.rcm.dashboard.dto.search.OrderSearchCriteria;
import com.rcm.dashboard.entity.enums.OrderStatus;
import com.rcm.dashboard.entity.enums.OrderType;
import com.rcm.dashboard.entity.enums.PaymentMethod;
import com.rcm.dashboard.repository.RestaurantRepository;
import com.rcm.dashboard.service.OrderService;
import com.rcm.dashboard.util.QueryStringBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class OrderWebController {

    private final OrderService orderService;
    private final RestaurantRepository restaurantRepository;

    @GetMapping("/orders")
    public String list(
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) OrderType orderType,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String customerName,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        OrderSearchCriteria criteria = OrderSearchCriteria.builder()
                .orderNumber(orderNumber).restaurantId(restaurantId).orderType(orderType)
                .status(status).paymentMethod(paymentMethod)
                .startDate(startDate).endDate(endDate).customerName(customerName)
                .build();

        Page<OrderResponse> results = orderService.search(
                criteria, PageRequest.of(page, 20, Sort.by("orderTime").descending()));

        model.addAttribute("results", results);
        model.addAttribute("criteria", criteria);
        model.addAttribute("restaurants", restaurantRepository.findAll());
        model.addAttribute("orderTypes", OrderType.values());
        model.addAttribute("orderStatuses", OrderStatus.values());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("activePage", "orders");
        model.addAttribute("extraQuery", QueryStringBuilder.create()
                .add("orderNumber", orderNumber).add("restaurantId", restaurantId)
                .add("orderType", orderType).add("status", status).add("paymentMethod", paymentMethod)
                .add("startDate", startDate).add("endDate", endDate).add("customerName", customerName)
                .build());
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getById(id));
        model.addAttribute("activePage", "orders");
        return "order-detail";
    }
}
