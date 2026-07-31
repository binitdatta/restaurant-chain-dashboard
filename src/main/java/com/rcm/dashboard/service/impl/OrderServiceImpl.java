package com.rcm.dashboard.service.impl;

import com.rcm.dashboard.dto.response.OrderResponse;
import com.rcm.dashboard.dto.search.OrderSearchCriteria;
import com.rcm.dashboard.entity.CustomerOrder;
import com.rcm.dashboard.exception.ResourceNotFoundException;
import com.rcm.dashboard.mapper.OrderMapper;
import com.rcm.dashboard.repository.CustomerOrderRepository;
import com.rcm.dashboard.service.OrderService;
import com.rcm.dashboard.specification.OrderSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final OrderMapper orderMapper;

    @Override
    public Page<OrderResponse> search(OrderSearchCriteria criteria, Pageable pageable) {
        return customerOrderRepository.findAll(OrderSpecifications.fromCriteria(criteria), pageable)
                .map(orderMapper::toSummaryResponse);
    }

    @Override
    public OrderResponse getById(Long id) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return orderMapper.toResponse(order);
    }
}
