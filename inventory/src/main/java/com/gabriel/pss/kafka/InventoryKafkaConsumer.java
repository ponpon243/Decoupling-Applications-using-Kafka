package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Order;
import com.gabriel.pss.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class InventoryKafkaConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryKafkaConsumer.class);

    private final InventoryService inventoryService;

    public InventoryKafkaConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "pss_order", groupId = "inventoryGroup")
    public void consume(Order order) {
        LOGGER.info("Inventory consumer received order -> {}", order);
        inventoryService.deductStockForOrder(order);
    }
}
