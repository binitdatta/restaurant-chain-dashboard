package com.rcm.dashboard.controller.api;

import com.rcm.dashboard.dto.response.InventoryItemResponse;
import com.rcm.dashboard.dto.search.InventorySearchCriteria;
import com.rcm.dashboard.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryApiController {

    private final InventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<Page<InventoryItemResponse>> search(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) Boolean belowThresholdOnly,
            @PageableDefault(size = 25, sort = "itemName") Pageable pageable) {

        InventorySearchCriteria criteria = InventorySearchCriteria.builder()
                .restaurantId(restaurantId).category(category).itemName(itemName)
                .belowThresholdOnly(belowThresholdOnly)
                .build();

        return ResponseEntity.ok(inventoryService.search(criteria, pageable));
    }

    @GetMapping("/low-stock-count")
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<Long> lowStockCount() {
        return ResponseEntity.ok(inventoryService.countBelowThreshold());
    }
}
