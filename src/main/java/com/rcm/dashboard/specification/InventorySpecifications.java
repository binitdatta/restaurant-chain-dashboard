package com.rcm.dashboard.specification;

import com.rcm.dashboard.dto.search.InventorySearchCriteria;
import com.rcm.dashboard.entity.InventoryItem;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class InventorySpecifications {

    private InventorySpecifications() {
    }

    public static Specification<InventoryItem> fromCriteria(InventorySearchCriteria criteria) {
        return Specification
                .where(restaurantEquals(criteria.getRestaurantId()))
                .and(categoryEquals(criteria.getCategory()))
                .and(itemNameContains(criteria.getItemName()))
                .and(belowThreshold(criteria.getBelowThresholdOnly()));
    }

    private static Specification<InventoryItem> restaurantEquals(Long restaurantId) {
        if (restaurantId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("restaurant").get("id"), restaurantId);
    }

    private static Specification<InventoryItem> categoryEquals(String category) {
        if (!StringUtils.hasText(category)) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    private static Specification<InventoryItem> itemNameContains(String itemName) {
        if (!StringUtils.hasText(itemName)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.lower(root.get("itemName")), "%" + itemName.toLowerCase() + "%");
    }

    private static Specification<InventoryItem> belowThreshold(Boolean belowThresholdOnly) {
        if (belowThresholdOnly == null || !belowThresholdOnly) {
            return null;
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("quantityOnHand"), root.get("reorderThreshold"));
    }
}
