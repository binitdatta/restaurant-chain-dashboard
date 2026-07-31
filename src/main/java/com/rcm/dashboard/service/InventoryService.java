package com.rcm.dashboard.service;

import com.rcm.dashboard.dto.response.InventoryItemResponse;
import com.rcm.dashboard.dto.search.InventorySearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InventoryService {

    Page<InventoryItemResponse> search(InventorySearchCriteria criteria, Pageable pageable);

    long countBelowThreshold();
}
