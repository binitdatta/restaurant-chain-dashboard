package com.rcm.dashboard.service;

import com.rcm.dashboard.dto.response.RestaurantResponse;
import com.rcm.dashboard.dto.search.RestaurantSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RestaurantService {

    Page<RestaurantResponse> search(RestaurantSearchCriteria criteria, Pageable pageable);

    RestaurantResponse getById(Long id);
}
