package com.gabriel.pss.service;

import com.gabriel.pss.entity.InventoryItemEntity;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(InventoryService.class)
class InventoryServiceTest {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    void deductStockForOrderReducesQuantitiesInDatabase() {
        InventoryItemEntity laptopStock = new InventoryItemEntity();
        laptopStock.setProductId(101);
        laptopStock.setItemName("Laptop");
        laptopStock.setStockQuantity(10);
        laptopStock.setUom("pcs");
        inventoryRepository.save(laptopStock);

        InventoryItemEntity mouseStock = new InventoryItemEntity();
        mouseStock.setProductId(102);
        mouseStock.setItemName("Mouse");
        mouseStock.setStockQuantity(5);
        mouseStock.setUom("pcs");
        inventoryRepository.save(mouseStock);

        Item soldLaptop = new Item();
        soldLaptop.setProductId(101);
        soldLaptop.setItemName("Laptop");
        soldLaptop.setQuantity(2);
        soldLaptop.setPrice(1500);
        soldLaptop.setUom("pcs");

        Item soldMouse = new Item();
        soldMouse.setProductId(102);
        soldMouse.setItemName("Mouse");
        soldMouse.setQuantity(7);
        soldMouse.setPrice(25);
        soldMouse.setUom("pcs");

        Order order = new Order();
        order.setId(5001);
        order.setCustomerName("Jane Doe");
        order.setItems(List.of(soldLaptop, soldMouse));

        inventoryService.deductStockForOrder(order);

        assertThat(inventoryRepository.findById(101).orElseThrow().getStockQuantity()).isEqualTo(8);
        assertThat(inventoryRepository.findById(102).orElseThrow().getStockQuantity()).isEqualTo(0);
    }
}
