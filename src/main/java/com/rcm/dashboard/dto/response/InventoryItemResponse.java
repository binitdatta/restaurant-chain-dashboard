package com.rcm.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItemResponse {
    private Long id;
    private String itemName;
    private String category;
    private String unitOfMeasure;
    private BigDecimal quantityOnHand;
    private BigDecimal reorderThreshold;
    private BigDecimal unitCost;
    private String supplierName;
    private LocalDate lastRestockedDate;
    private String restaurantName;
    private Long restaurantId;
    private boolean belowThreshold;
}
