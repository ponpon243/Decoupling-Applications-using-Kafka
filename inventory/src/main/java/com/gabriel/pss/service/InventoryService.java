package com.gabriel.pss.service;

import com.gabriel.pss.entity.InventoryItemEntity;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class InventoryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Reduces warehouse stock quantities for each item included in the sold order.
     */
    @Transactional
    public void deductStockForOrder(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            LOGGER.warn("Order id={} has no items to deduct from inventory", order.getId());
            return;
        }

        for (Item soldItem : order.getItems()) {
            Optional<InventoryItemEntity> existingOpt = inventoryRepository.findById(soldItem.getProductId());
            if (existingOpt.isEmpty()) {
                LOGGER.warn("No inventory record found for productId={} ({})",
                        soldItem.getProductId(), soldItem.getItemName());
                continue;
            }

            InventoryItemEntity stockItem = existingOpt.get();
            int currentStock = stockItem.getStockQuantity();
            int requestedQty = Math.max(0, soldItem.getQuantity());

            if (currentStock < requestedQty) {
                LOGGER.warn("Insufficient stock for productId={} ({}): available={}, sold={}. Clamping stock to 0.",
                        soldItem.getProductId(), stockItem.getItemName(), currentStock, requestedQty);
            }

            int updatedStock = Math.max(0, currentStock - requestedQty);
            stockItem.setStockQuantity(updatedStock);
            stockItem.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(stockItem);

            LOGGER.info("Updated inventory for productId={} ({}): {} -> {}",
                    stockItem.getProductId(), stockItem.getItemName(), currentStock, updatedStock);
        }
    }
}
