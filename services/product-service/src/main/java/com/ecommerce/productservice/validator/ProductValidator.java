package com.ecommerce.productservice.validator;

import com.ecommerce.productservice.dto.ProductRequestDto;
import com.ecommerce.productservice.dto.ProductUpdateDto;
import com.ecommerce.productservice.exception.InvalidProductDataException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProductValidator {

    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 1000;

    public void validateProductCreation(ProductRequestDto requestDto) {
        validateName(requestDto.getName());
        validateSku(requestDto.getSku());
        validatePrice(requestDto.getPrice());
        validateStockQuantity(requestDto.getStockQuantity());
        validateBrand(requestDto.getBrand());
        
        if (requestDto.getDescription() != null && requestDto.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidProductDataException("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
    }

    public void validateProductUpdate(ProductUpdateDto updateDto) {
        if (updateDto.getName() != null) {
            validateName(updateDto.getName());
        }
        if (updateDto.getPrice() != null) {
            validatePrice(updateDto.getPrice());
        }
        if (updateDto.getStockQuantity() != null) {
            validateStockQuantity(updateDto.getStockQuantity());
        }
        if (updateDto.getBrand() != null) {
            validateBrand(updateDto.getBrand());
        }
        if (updateDto.getDescription() != null && updateDto.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidProductDataException("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidProductDataException("Product name cannot be empty");
        }
        if (name.length() < MIN_NAME_LENGTH || name.length() > MAX_NAME_LENGTH) {
            throw new InvalidProductDataException("Product name must be between " + MIN_NAME_LENGTH + " and " + MAX_NAME_LENGTH + " characters");
        }
    }

    private void validateSku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new InvalidProductDataException("SKU cannot be empty");
        }
        if (!sku.matches("^[A-Z0-9-]+$")) {
            throw new InvalidProductDataException("SKU must contain only uppercase letters, numbers, and hyphens");
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new InvalidProductDataException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductDataException("Price must be greater than zero");
        }
        if (price.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new InvalidProductDataException("Price exceeds maximum allowed value");
        }
    }

    private void validateStockQuantity(Integer stockQuantity) {
        if (stockQuantity == null) {
            throw new InvalidProductDataException("Stock quantity cannot be null");
        }
        if (stockQuantity < 0) {
            throw new InvalidProductDataException("Stock quantity cannot be negative");
        }
    }

    private void validateBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new InvalidProductDataException("Brand cannot be empty");
        }
        if (brand.length() < 2 || brand.length() > 50) {
            throw new InvalidProductDataException("Brand must be between 2 and 50 characters");
        }
    }
}
