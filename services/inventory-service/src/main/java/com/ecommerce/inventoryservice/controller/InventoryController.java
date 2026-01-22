package com.ecommerce.inventoryservice.controller;

import com.ecommerce.inventoryservice.dto.InventoryItemRequestDto;
import com.ecommerce.inventoryservice.dto.InventoryItemResponseDto;
import com.ecommerce.inventoryservice.dto.StockMovementDto;
import com.ecommerce.inventoryservice.entity.StockMovement;
import com.ecommerce.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryItemResponseDto> createInventoryItem(@Valid @RequestBody InventoryItemRequestDto requestDto) {
        logger.info("Received request to create inventory item for product ID: {}", requestDto.getProductId());
        InventoryItemResponseDto response = inventoryService.createInventoryItem(requestDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryItemResponseDto> getInventoryByProductId(@PathVariable Long productId) {
        logger.info("Received request to get inventory for product ID: {}", productId);
        InventoryItemResponseDto response = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<InventoryItemResponseDto>> getAllInventoryItems() {
        logger.info("Received request to get all inventory items");
        List<InventoryItemResponseDto> response = inventoryService.getAllInventoryItems();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryItemResponseDto>> getLowStockItems() {
        logger.info("Received request to get low stock items");
        List<InventoryItemResponseDto> response = inventoryService.getLowStockItems();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/out-of-stock")
    public ResponseEntity<List<InventoryItemResponseDto>> getOutOfStockItems() {
        logger.info("Received request to get out of stock items");
        List<InventoryItemResponseDto> response = inventoryService.getOutOfStockItems();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add-stock")
    public ResponseEntity<Void> addStock(@Valid @RequestBody StockMovementDto movementDto) {
        logger.info("Received request to add stock for product ID: {}", movementDto.getProductId());
        inventoryService.addStock(movementDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reduce-stock")
    public ResponseEntity<Void> reduceStock(@RequestParam Long productId, @RequestParam Integer quantity) {
        logger.info("Received request to reduce stock for product ID: {} by quantity: {}", productId, quantity);
        inventoryService.reduceStock(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reserve-stock")
    public ResponseEntity<Void> reserveStock(@RequestParam Long productId, @RequestParam Integer quantity) {
        logger.info("Received request to reserve stock for product ID: {} - Quantity: {}", productId, quantity);
        inventoryService.reserveStock(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/release-stock")
    public ResponseEntity<Void> releaseReservedStock(@RequestParam Long productId, @RequestParam Integer quantity) {
        logger.info("Received request to release reserved stock for product ID: {} - Quantity: {}", productId, quantity);
        inventoryService.releaseReservedStock(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/adjust-stock")
    public ResponseEntity<Void> adjustStock(@Valid @RequestBody StockMovementDto movementDto) {
        logger.info("Received request to adjust stock for product ID: {}", movementDto.getProductId());
        inventoryService.adjustStock(movementDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkAvailability(@RequestParam Long productId, @RequestParam Integer quantity) {
        logger.info("Checking availability for product ID: {} - Quantity: {}", productId, quantity);
        boolean isAvailable = inventoryService.checkAvailability(productId, quantity);
        return ResponseEntity.ok(isAvailable);
    }

    @GetMapping("/movements/{productId}")
    public ResponseEntity<List<StockMovement>> getStockMovementHistory(@PathVariable Long productId) {
        logger.info("Received request to get stock movement history for product ID: {}", productId);
        List<StockMovement> response = inventoryService.getStockMovementHistory(productId);
        return ResponseEntity.ok(response);
    }
}
