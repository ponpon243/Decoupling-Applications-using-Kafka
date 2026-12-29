package com.gabriel.pss.kafka;

import com.gabriel.pss.entity.OrderEntity;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.service.OrderPersistenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class JsonKafkaConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(JsonKafkaConsumer.class);

    private final OrderPersistenceService orderPersistenceService;

    public JsonKafkaConsumer(OrderPersistenceService orderPersistenceService) {
        this.orderPersistenceService = orderPersistenceService;
    }

    @KafkaListener(topics = "pss_order", groupId = "myGroup")
    public void consume(Order order) {
        LOGGER.info("Json message received -> {}", order);
        OrderEntity saved = orderPersistenceService.saveOrder(order);
        LOGGER.info("Order persisted with DB id={} and {} item(s)", saved.getId(), saved.getItems().size());
    }
}
