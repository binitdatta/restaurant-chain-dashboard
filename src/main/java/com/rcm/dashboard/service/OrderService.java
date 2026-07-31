package com.rcm.dashboard.service;

import com.rcm.dashboard.dto.response.OrderResponse;
import com.rcm.dashboard.dto.search.OrderSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    Page<OrderResponse> search(OrderSearchCriteria criteria, Pageable pageable);

    OrderResponse getById(Long id);
}
