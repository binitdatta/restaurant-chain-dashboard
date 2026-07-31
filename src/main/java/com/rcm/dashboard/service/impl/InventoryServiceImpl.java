package com.rcm.dashboard.service.impl;

import com.rcm.dashboard.dto.response.InventoryItemResponse;
import com.rcm.dashboard.dto.search.InventorySearchCriteria;
import com.rcm.dashboard.mapper.InventoryMapper;
import com.rcm.dashboard.repository.InventoryItemRepository;
import com.rcm.dashboard.service.InventoryService;
import com.rcm.dashboard.specification.InventorySpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryMapper inventoryMapper;

    @Override
    public Page<InventoryItemResponse> search(InventorySearchCriteria criteria, Pageable pageable) {
        return inventoryItemRepository.findAll(InventorySpecifications.fromCriteria(criteria), pageable)
                .map(inventoryMapper::toResponse);
    }

    @Override
    public long countBelowThreshold() {
        return inventoryItemRepository.findAllBelowReorderThreshold().size();
    }
}
