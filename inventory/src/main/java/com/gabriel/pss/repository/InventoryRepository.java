package com.gabriel.pss.repository;

import com.gabriel.pss.entity.InventoryItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItemEntity, Integer> {
}
