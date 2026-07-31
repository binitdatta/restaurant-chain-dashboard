package com.rcm.dashboard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(name = "item_name", nullable = false, length = 120)
    private String itemName;

    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @Column(name = "unit_of_measure", nullable = false, length = 20)
    private String unitOfMeasure;

    @Column(name = "quantity_on_hand", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantityOnHand;

    @Column(name = "reorder_threshold", nullable = false, precision = 10, scale = 2)
    private BigDecimal reorderThreshold;

    @Column(name = "unit_cost", nullable = false, precision = 8, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "supplier_name", nullable = false, length = 120)
    private String supplierName;

    @Column(name = "last_restocked_date")
    private LocalDate lastRestockedDate;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Transient
    public boolean isBelowReorderThreshold() {
        return quantityOnHand != null && reorderThreshold != null
                && quantityOnHand.compareTo(reorderThreshold) <= 0;
    }
}
