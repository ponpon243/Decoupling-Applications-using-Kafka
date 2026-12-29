package com.gabriel.pss.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
public class InventoryItemEntity {

    @Id
    private int productId;

    private String itemName;
    private int stockQuantity;
    private String uom;
    private LocalDateTime updatedAt;
}
