package com.gabriel.pss.service;

import com.gabriel.pss.entity.OrderEntity;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(OrderPersistenceService.class)
class OrderPersistenceServiceTest {

    @Autowired
    private OrderPersistenceService orderPersistenceService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void saveOrderPersistsOrderAndItems() {
        Item laptop = new Item();
        laptop.setProductId(101);
        laptop.setItemName("Laptop");
        laptop.setQuantity(2);
        laptop.setPrice(1500);
        laptop.setUom("pcs");

        Item mouse = new Item();
        mouse.setProductId(102);
        mouse.setItemName("Mouse");
        mouse.setQuantity(3);
        mouse.setPrice(25);
        mouse.setUom("pcs");

        Order order = new Order();
        order.setId(5001);
        order.setCustomerName("Jane Doe");
        order.setShippingAddress("42 Oak Ave");
        order.setItems(List.of(laptop, mouse));

        OrderEntity saved = orderPersistenceService.saveOrder(order);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getExternalOrderId()).isEqualTo(5001);
        assertThat(saved.getCustomerName()).isEqualTo("Jane Doe");
        assertThat(saved.getStatus()).isEqualTo("RECEIVED");
        assertThat(saved.getTotalAmount()).isEqualTo(3075);
        assertThat(saved.getItems()).hasSize(2);

        OrderEntity reloaded = orderRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getItems())
                .extracting(item -> item.getItemName() + ":" + item.getQuantity())
                .containsExactlyInAnyOrder("Laptop:2", "Mouse:3");
    }
}
