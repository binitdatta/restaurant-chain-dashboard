package com.rcm.dashboard.repository;

import com.rcm.dashboard.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryItemRepository
        extends JpaRepository<InventoryItem, Long>, JpaSpecificationExecutor<InventoryItem> {

    @Query("select i from InventoryItem i where i.quantityOnHand <= i.reorderThreshold")
    List<InventoryItem> findAllBelowReorderThreshold();
}
