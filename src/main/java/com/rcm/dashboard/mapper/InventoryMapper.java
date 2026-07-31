package com.rcm.dashboard.mapper;

import com.rcm.dashboard.dto.response.InventoryItemResponse;
import com.rcm.dashboard.entity.InventoryItem;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryItemResponse toResponse(InventoryItem item) {
        if (item == null) {
            return null;
        }
        return InventoryItemResponse.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .category(item.getCategory())
                .unitOfMeasure(item.getUnitOfMeasure())
                .quantityOnHand(item.getQuantityOnHand())
                .reorderThreshold(item.getReorderThreshold())
                .unitCost(item.getUnitCost())
                .supplierName(item.getSupplierName())
                .lastRestockedDate(item.getLastRestockedDate())
                .restaurantId(item.getRestaurant() != null ? item.getRestaurant().getId() : null)
                .restaurantName(item.getRestaurant() != null ? item.getRestaurant().getName() : null)
                .belowThreshold(item.isBelowReorderThreshold())
                .build();
    }
}
