package com.rcm.dashboard.dto.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventorySearchCriteria {
    private Long restaurantId;
    private String category;
    private String itemName;
    private Boolean belowThresholdOnly;
}
