package com.rcm.dashboard.service.impl;

import com.rcm.dashboard.dto.response.RestaurantResponse;
import com.rcm.dashboard.dto.search.RestaurantSearchCriteria;
import com.rcm.dashboard.entity.Restaurant;
import com.rcm.dashboard.exception.ResourceNotFoundException;
import com.rcm.dashboard.mapper.RestaurantMapper;
import com.rcm.dashboard.repository.RestaurantRepository;
import com.rcm.dashboard.service.RestaurantService;
import com.rcm.dashboard.specification.RestaurantSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantMapper restaurantMapper;

    @Override
    public Page<RestaurantResponse> search(RestaurantSearchCriteria criteria, Pageable pageable) {
        return restaurantRepository.findAll(RestaurantSpecifications.fromCriteria(criteria), pageable)
                .map(restaurantMapper::toResponse);
    }

    @Override
    public RestaurantResponse getById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return restaurantMapper.toResponse(restaurant);
    }
}
