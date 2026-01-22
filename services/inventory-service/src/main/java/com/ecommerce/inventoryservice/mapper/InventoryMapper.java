package com.ecommerce.inventoryservice.mapper;

import com.ecommerce.inventoryservice.dto.InventoryItemRequestDto;
import com.ecommerce.inventoryservice.dto.InventoryItemResponseDto;
import com.ecommerce.inventoryservice.entity.InventoryItem;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryItem toEntity(InventoryItemRequestDto requestDto) {
        InventoryItem item = new InventoryItem();
        item.setProductId(requestDto.getProductId());
        item.setProductName(requestDto.getProductName());
        item.setQuantity(requestDto.getQuantity());
        item.setWarehouseLocation(requestDto.getWarehouseLocation());
        item.setReorderLevel(requestDto.getReorderLevel());
        item.setReorderQuantity(requestDto.getReorderQuantity());
        return item;
    }

    public InventoryItemResponseDto toResponseDto(InventoryItem item) {
        InventoryItemResponseDto responseDto = new InventoryItemResponseDto();
        responseDto.setId(item.getId());
        responseDto.setProductId(item.getProductId());
        responseDto.setProductName(item.getProductName());
        responseDto.setQuantity(item.getQuantity());
        responseDto.setReservedQuantity(item.getReservedQuantity());
        responseDto.setAvailableQuantity(item.getAvailableQuantity());
        responseDto.setWarehouseLocation(item.getWarehouseLocation());
        responseDto.setReorderLevel(item.getReorderLevel());
        responseDto.setReorderQuantity(item.getReorderQuantity());
        responseDto.setStatus(item.getStatus());
        responseDto.setLastRestocked(item.getLastRestocked());
        responseDto.setCreatedAt(item.getCreatedAt());
        responseDto.setUpdatedAt(item.getUpdatedAt());
        return responseDto;
    }
}
