package com.ecommerce.orderservice.validator;

import com.ecommerce.orderservice.dto.OrderItemDto;
import com.ecommerce.orderservice.dto.OrderRequestDto;
import com.ecommerce.orderservice.exception.InvalidOrderDataException;
import org.springframework.stereotype.Component;

@Component
public class OrderValidator {

    private static final int MIN_ADDRESS_LENGTH = 10;
    private static final int MAX_ADDRESS_LENGTH = 500;
    private static final int MAX_NOTES_LENGTH = 500;

    public void validateOrderCreation(OrderRequestDto requestDto) {
        validateUserId(requestDto.getUserId());
        validateOrderItems(requestDto.getItems());
        validateShippingAddress(requestDto.getShippingAddress());
        validateNotes(requestDto.getNotes());
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new InvalidOrderDataException("Invalid user ID");
        }
    }

    private void validateOrderItems(java.util.List<OrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderDataException("Order must contain at least one item");
        }

        for (OrderItemDto item : items) {
            if (item.getProductId() == null || item.getProductId() <= 0) {
                throw new InvalidOrderDataException("Invalid product ID in order item");
            }
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new InvalidOrderDataException("Quantity must be at least 1");
            }
        }
    }

    private void validateShippingAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidOrderDataException("Shipping address is required");
        }
        if (address.length() < MIN_ADDRESS_LENGTH || address.length() > MAX_ADDRESS_LENGTH) {
            throw new InvalidOrderDataException("Shipping address must be between " + MIN_ADDRESS_LENGTH + " and " + MAX_ADDRESS_LENGTH + " characters");
        }
    }

    private void validateNotes(String notes) {
        if (notes != null && notes.length() > MAX_NOTES_LENGTH) {
            throw new InvalidOrderDataException("Notes cannot exceed " + MAX_NOTES_LENGTH + " characters");
        }
    }
}
