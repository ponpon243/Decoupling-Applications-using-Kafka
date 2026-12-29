package com.gabriel.pss.service;

import com.gabriel.pss.entity.OrderEntity;
import com.gabriel.pss.entity.OrderItemEntity;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderPersistenceService {

    private final OrderRepository orderRepository;

    public OrderPersistenceService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Converts an incoming Kafka Order payload into JPA entities and persists it with its items.
     */
    @Transactional
    public OrderEntity saveOrder(Order order) {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setExternalOrderId(order.getId());
        orderEntity.setCustomerName(order.getCustomerName());
        orderEntity.setShippingAddress(order.getShippingAddress());
        orderEntity.setStatus(
                order.getStatus() != null && !order.getStatus().isBlank() ? order.getStatus() : "RECEIVED"
        );
        orderEntity.setCreatedAt(LocalDateTime.now());

        int total = 0;
        if (order.getItems() != null) {
            for (Item item : order.getItems()) {
                OrderItemEntity itemEntity = new OrderItemEntity();
                itemEntity.setProductId(item.getProductId());
                itemEntity.setItemName(item.getItemName());
                itemEntity.setQuantity(item.getQuantity());
                itemEntity.setPrice(item.getPrice());
                itemEntity.setUom(item.getUom());
                orderEntity.addItem(itemEntity);
                total += item.getPrice() * item.getQuantity();
            }
        }
        orderEntity.setTotalAmount(total);
        return orderRepository.save(orderEntity);
    }
}
