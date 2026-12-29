package com.gabriel.pss.controller;

import com.gabriel.pss.entity.InventoryItemEntity;
import com.gabriel.pss.repository.InventoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping
    public List<InventoryItemEntity> getAllStock() {
        return inventoryRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<InventoryItemEntity> upsertStock(@RequestBody InventoryItemEntity item) {
        item.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(inventoryRepository.save(item));
    }
}
