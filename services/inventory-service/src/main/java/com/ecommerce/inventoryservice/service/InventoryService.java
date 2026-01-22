package com.ecommerce.inventoryservice.service;

import com.ecommerce.inventoryservice.dto.InventoryItemRequestDto;
import com.ecommerce.inventoryservice.dto.InventoryItemResponseDto;
import com.ecommerce.inventoryservice.dto.StockMovementDto;
import com.ecommerce.inventoryservice.entity.*;
import com.ecommerce.inventoryservice.exception.DuplicateProductException;
import com.ecommerce.inventoryservice.exception.InsufficientStockException;
import com.ecommerce.inventoryservice.exception.InventoryItemNotFoundException;
import com.ecommerce.inventoryservice.mapper.InventoryMapper;
import com.ecommerce.inventoryservice.repository.InventoryItemRepository;
import com.ecommerce.inventoryservice.repository.StockMovementRepository;
import com.ecommerce.inventoryservice.validator.InventoryValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryItemRepository inventoryItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryMapper inventoryMapper;
    private final InventoryValidator inventoryValidator;

    public InventoryService(InventoryItemRepository inventoryItemRepository,
                            StockMovementRepository stockMovementRepository,
                            InventoryMapper inventoryMapper,
                            InventoryValidator inventoryValidator) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.inventoryMapper = inventoryMapper;
        this.inventoryValidator = inventoryValidator;
    }

    @Transactional
    public InventoryItemResponseDto createInventoryItem(InventoryItemRequestDto requestDto) {
        logger.info("Creating inventory item for product ID: {}", requestDto.getProductId());

        inventoryValidator.validateInventoryCreation(requestDto);

        if (inventoryItemRepository.existsByProductId(requestDto.getProductId())) {
            logger.error("Inventory item already exists for product ID: {}", requestDto.getProductId());
            throw new DuplicateProductException("Inventory item already exists for product ID: " + requestDto.getProductId());
        }

        InventoryItem item = inventoryMapper.toEntity(requestDto);
        updateInventoryStatus(item);

        InventoryItem savedItem = inventoryItemRepository.save(item);

        recordStockMovement(savedItem.getProductId(), MovementType.STOCK_IN, 
                           requestDto.getQuantity(), 0, requestDto.getQuantity(), 
                           "Initial stock", null);

        logger.info("Inventory item created successfully for product ID: {}", savedItem.getProductId());
        return inventoryMapper.toResponseDto(savedItem);
    }

    @Transactional(readOnly = true)
    public InventoryItemResponseDto getInventoryByProductId(Long productId) {
        logger.info("Fetching inventory for product ID: {}", productId);

        InventoryItem item = findInventoryByProductIdOrThrow(productId);
        return inventoryMapper.toResponseDto(item);
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponseDto> getAllInventoryItems() {
        logger.info("Fetching all inventory items");

        return inventoryItemRepository.findAll()
                .stream()
                .map(inventoryMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponseDto> getLowStockItems() {
        logger.info("Fetching low stock items");

        return inventoryItemRepository.findByStatus(InventoryStatus.LOW_STOCK)
                .stream()
                .map(inventoryMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponseDto> getOutOfStockItems() {
        logger.info("Fetching out of stock items");

        return inventoryItemRepository.findByStatus(InventoryStatus.OUT_OF_STOCK)
                .stream()
                .map(inventoryMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void addStock(StockMovementDto movementDto) {
        logger.info("Adding stock for product ID: {} - Quantity: {}", 
                   movementDto.getProductId(), movementDto.getQuantity());

        InventoryItem item = findInventoryByProductIdOrThrow(movementDto.getProductId());

        int previousQuantity = item.getQuantity();
        int newQuantity = previousQuantity + movementDto.getQuantity();

        item.setQuantity(newQuantity);
        item.setLastRestocked(LocalDateTime.now());
        updateInventoryStatus(item);

        inventoryItemRepository.save(item);

        recordStockMovement(item.getProductId(), movementDto.getMovementType(), 
                           movementDto.getQuantity(), previousQuantity, newQuantity,
                           movementDto.getReference(), movementDto.getNotes());

        logger.info("Stock added successfully for product ID: {}", item.getProductId());
    }

    @Transactional
    public void reduceStock(Long productId, Integer quantity) {
        logger.info("Reducing stock for product ID: {} - Quantity: {}", productId, quantity);

        InventoryItem item = findInventoryByProductIdOrThrow(productId);

        if (item.getAvailableQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product ID: " + productId);
        }

        int previousQuantity = item.getQuantity();
        int newQuantity = previousQuantity - quantity;

        item.setQuantity(newQuantity);
        updateInventoryStatus(item);

        inventoryItemRepository.save(item);

        recordStockMovement(productId, MovementType.STOCK_OUT, quantity, 
                           previousQuantity, newQuantity, "Order fulfillment", null);

        logger.info("Stock reduced successfully for product ID: {}", productId);
    }

    @Transactional
    public void reserveStock(Long productId, Integer quantity) {
        logger.info("Reserving stock for product ID: {} - Quantity: {}", productId, quantity);

        InventoryItem item = findInventoryByProductIdOrThrow(productId);

        if (item.getAvailableQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient available stock for product ID: " + productId);
        }

        item.setReservedQuantity(item.getReservedQuantity() + quantity);
        inventoryItemRepository.save(item);

        logger.info("Stock reserved successfully for product ID: {}", productId);
    }

    @Transactional
    public void releaseReservedStock(Long productId, Integer quantity) {
        logger.info("Releasing reserved stock for product ID: {} - Quantity: {}", productId, quantity);

        InventoryItem item = findInventoryByProductIdOrThrow(productId);

        if (item.getReservedQuantity() < quantity) {
            logger.warn("Attempting to release more stock than reserved for product ID: {}", productId);
        }

        item.setReservedQuantity(Math.max(0, item.getReservedQuantity() - quantity));
        inventoryItemRepository.save(item);

        logger.info("Reserved stock released successfully for product ID: {}", productId);
    }

    @Transactional
    public void adjustStock(StockMovementDto movementDto) {
        logger.info("Adjusting stock for product ID: {}", movementDto.getProductId());

        InventoryItem item = findInventoryByProductIdOrThrow(movementDto.getProductId());

        int previousQuantity = item.getQuantity();
        int adjustment = movementDto.getQuantity();

        if (movementDto.getMovementType() == MovementType.DAMAGE) {
            adjustment = -adjustment;
        }

        int newQuantity = previousQuantity + adjustment;

        if (newQuantity < 0) {
            throw new InsufficientStockException("Adjustment would result in negative stock");
        }

        item.setQuantity(newQuantity);
        updateInventoryStatus(item);

        inventoryItemRepository.save(item);

        recordStockMovement(item.getProductId(), movementDto.getMovementType(), 
                           Math.abs(adjustment), previousQuantity, newQuantity,
                           movementDto.getReference(), movementDto.getNotes());

        logger.info("Stock adjusted successfully for product ID: {}", item.getProductId());
    }

    @Transactional(readOnly = true)
    public boolean checkAvailability(Long productId, Integer quantity) {
        InventoryItem item = findInventoryByProductIdOrThrow(productId);
        return item.getAvailableQuantity() >= quantity;
    }

    @Transactional(readOnly = true)
    public List<StockMovement> getStockMovementHistory(Long productId) {
        logger.info("Fetching stock movement history for product ID: {}", productId);
        return stockMovementRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    private InventoryItem findInventoryByProductIdOrThrow(Long productId) {
        return inventoryItemRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryItemNotFoundException("Inventory item not found for product ID: " + productId));
    }

    private void updateInventoryStatus(InventoryItem item) {
        if (item.getQuantity() == 0) {
            item.setStatus(InventoryStatus.OUT_OF_STOCK);
        } else if (item.getQuantity() <= item.getReorderLevel()) {
            item.setStatus(InventoryStatus.LOW_STOCK);
            logger.warn("Low stock alert for product ID: {} - Current: {}, Reorder Level: {}", 
                       item.getProductId(), item.getQuantity(), item.getReorderLevel());
        } else {
            item.setStatus(InventoryStatus.IN_STOCK);
        }
    }

    private void recordStockMovement(Long productId, MovementType movementType, 
                                     Integer quantity, Integer previousQuantity, 
                                     Integer newQuantity, String reference, String notes) {
        StockMovement movement = new StockMovement();
        movement.setProductId(productId);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReference(reference);
        movement.setNotes(notes);

        stockMovementRepository.save(movement);
    }
}
