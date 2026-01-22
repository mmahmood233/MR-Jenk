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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private InventoryValidator inventoryValidator;

    @InjectMocks
    private InventoryService inventoryService;

    private InventoryItem testInventoryItem;
    private InventoryItemRequestDto inventoryItemRequestDto;
    private InventoryItemResponseDto inventoryItemResponseDto;

    @BeforeEach
    void setUp() {
        testInventoryItem = new InventoryItem();
        testInventoryItem.setId(1L);
        testInventoryItem.setProductId(1L);
        testInventoryItem.setProductName("Test Product");
        testInventoryItem.setQuantity(100);
        testInventoryItem.setReservedQuantity(0);
        testInventoryItem.setWarehouseLocation("A-01");
        testInventoryItem.setReorderLevel(10);
        testInventoryItem.setReorderQuantity(50);
        testInventoryItem.setStatus(InventoryStatus.IN_STOCK);

        inventoryItemRequestDto = new InventoryItemRequestDto();
        inventoryItemRequestDto.setProductId(1L);
        inventoryItemRequestDto.setProductName("Test Product");
        inventoryItemRequestDto.setQuantity(100);
        inventoryItemRequestDto.setWarehouseLocation("A-01");
        inventoryItemRequestDto.setReorderLevel(10);
        inventoryItemRequestDto.setReorderQuantity(50);

        inventoryItemResponseDto = new InventoryItemResponseDto();
        inventoryItemResponseDto.setId(1L);
        inventoryItemResponseDto.setProductId(1L);
        inventoryItemResponseDto.setQuantity(100);
    }

    @Test
    void createInventoryItem_Success() {
        when(inventoryItemRepository.existsByProductId(1L)).thenReturn(false);
        when(inventoryMapper.toEntity(any(InventoryItemRequestDto.class))).thenReturn(testInventoryItem);
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(testInventoryItem);
        when(inventoryMapper.toResponseDto(any(InventoryItem.class))).thenReturn(inventoryItemResponseDto);
        when(stockMovementRepository.save(any(StockMovement.class))).thenReturn(new StockMovement());

        InventoryItemResponseDto result = inventoryService.createInventoryItem(inventoryItemRequestDto);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        verify(inventoryValidator).validateInventoryCreation(inventoryItemRequestDto);
        verify(inventoryItemRepository).save(any(InventoryItem.class));
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void createInventoryItem_DuplicateProduct_ThrowsException() {
        when(inventoryItemRepository.existsByProductId(1L)).thenReturn(true);

        assertThrows(DuplicateProductException.class, () -> {
            inventoryService.createInventoryItem(inventoryItemRequestDto);
        });

        verify(inventoryItemRepository, never()).save(any(InventoryItem.class));
    }

    @Test
    void getInventoryByProductId_Success() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));
        when(inventoryMapper.toResponseDto(any(InventoryItem.class))).thenReturn(inventoryItemResponseDto);

        InventoryItemResponseDto result = inventoryService.getInventoryByProductId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProductId());
        verify(inventoryItemRepository).findByProductId(1L);
    }

    @Test
    void getInventoryByProductId_NotFound_ThrowsException() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.empty());

        assertThrows(InventoryItemNotFoundException.class, () -> {
            inventoryService.getInventoryByProductId(1L);
        });
    }

    @Test
    void reduceStock_Success() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(testInventoryItem);
        when(stockMovementRepository.save(any(StockMovement.class))).thenReturn(new StockMovement());

        inventoryService.reduceStock(1L, 10);

        verify(inventoryItemRepository).save(argThat(item -> 
            item.getQuantity() == 90
        ));
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void reduceStock_InsufficientStock_ThrowsException() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));

        assertThrows(InsufficientStockException.class, () -> {
            inventoryService.reduceStock(1L, 200);
        });

        verify(inventoryItemRepository, never()).save(any(InventoryItem.class));
    }

    @Test
    void reserveStock_Success() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(testInventoryItem);

        inventoryService.reserveStock(1L, 20);

        verify(inventoryItemRepository).save(argThat(item -> 
            item.getReservedQuantity() == 20
        ));
    }

    @Test
    void reserveStock_InsufficientAvailable_ThrowsException() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));

        assertThrows(InsufficientStockException.class, () -> {
            inventoryService.reserveStock(1L, 200);
        });
    }

    @Test
    void releaseReservedStock_Success() {
        testInventoryItem.setReservedQuantity(20);
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(testInventoryItem);

        inventoryService.releaseReservedStock(1L, 10);

        verify(inventoryItemRepository).save(argThat(item -> 
            item.getReservedQuantity() == 10
        ));
    }

    @Test
    void checkAvailability_ReturnsTrue() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));

        boolean result = inventoryService.checkAvailability(1L, 50);

        assertTrue(result);
    }

    @Test
    void checkAvailability_ReturnsFalse() {
        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));

        boolean result = inventoryService.checkAvailability(1L, 200);

        assertFalse(result);
    }

    @Test
    void addStock_Success() {
        StockMovementDto movementDto = new StockMovementDto();
        movementDto.setProductId(1L);
        movementDto.setMovementType(MovementType.STOCK_IN);
        movementDto.setQuantity(50);

        when(inventoryItemRepository.findByProductId(1L)).thenReturn(Optional.of(testInventoryItem));
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(testInventoryItem);
        when(stockMovementRepository.save(any(StockMovement.class))).thenReturn(new StockMovement());

        inventoryService.addStock(movementDto);

        verify(inventoryItemRepository).save(argThat(item -> 
            item.getQuantity() == 150
        ));
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void getLowStockItems_Success() {
        List<InventoryItem> items = Arrays.asList(testInventoryItem);
        when(inventoryItemRepository.findByStatus(InventoryStatus.LOW_STOCK)).thenReturn(items);
        when(inventoryMapper.toResponseDto(any(InventoryItem.class))).thenReturn(inventoryItemResponseDto);

        List<InventoryItemResponseDto> result = inventoryService.getLowStockItems();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(inventoryItemRepository).findByStatus(InventoryStatus.LOW_STOCK);
    }
}
