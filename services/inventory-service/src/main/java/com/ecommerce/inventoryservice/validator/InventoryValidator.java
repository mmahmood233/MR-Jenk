package com.ecommerce.inventoryservice.validator;

import com.ecommerce.inventoryservice.dto.InventoryItemRequestDto;
import com.ecommerce.inventoryservice.exception.InvalidInventoryDataException;
import org.springframework.stereotype.Component;

@Component
public class InventoryValidator {

    public void validateInventoryCreation(InventoryItemRequestDto requestDto) {
        validateProductId(requestDto.getProductId());
        validateProductName(requestDto.getProductName());
        validateQuantity(requestDto.getQuantity());
        validateWarehouseLocation(requestDto.getWarehouseLocation());
        validateReorderLevel(requestDto.getReorderLevel());
        validateReorderQuantity(requestDto.getReorderQuantity());
    }

    private void validateProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new InvalidInventoryDataException("Invalid product ID");
        }
    }

    private void validateProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new InvalidInventoryDataException("Product name cannot be empty");
        }
        if (productName.length() < 3 || productName.length() > 100) {
            throw new InvalidInventoryDataException("Product name must be between 3 and 100 characters");
        }
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new InvalidInventoryDataException("Quantity cannot be negative");
        }
    }

    private void validateWarehouseLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidInventoryDataException("Warehouse location cannot be empty");
        }
        if (location.length() < 2 || location.length() > 100) {
            throw new InvalidInventoryDataException("Warehouse location must be between 2 and 100 characters");
        }
    }

    private void validateReorderLevel(Integer reorderLevel) {
        if (reorderLevel == null || reorderLevel < 0) {
            throw new InvalidInventoryDataException("Reorder level cannot be negative");
        }
    }

    private void validateReorderQuantity(Integer reorderQuantity) {
        if (reorderQuantity == null || reorderQuantity < 1) {
            throw new InvalidInventoryDataException("Reorder quantity must be at least 1");
        }
    }
}
