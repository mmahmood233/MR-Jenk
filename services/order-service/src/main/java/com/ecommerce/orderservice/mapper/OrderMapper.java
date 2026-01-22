package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.dto.OrderItemResponseDto;
import com.ecommerce.orderservice.dto.OrderResponseDto;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponseDto toResponseDto(Order order) {
        OrderResponseDto responseDto = new OrderResponseDto();
        responseDto.setId(order.getId());
        responseDto.setOrderNumber(order.getOrderNumber());
        responseDto.setUserId(order.getUserId());
        responseDto.setItems(order.getOrderItems().stream()
                .map(this::toOrderItemResponseDto)
                .collect(Collectors.toList()));
        responseDto.setTotalAmount(order.getTotalAmount());
        responseDto.setStatus(order.getStatus());
        responseDto.setPaymentMethod(order.getPaymentMethod());
        responseDto.setPaymentStatus(order.getPaymentStatus());
        responseDto.setShippingAddress(order.getShippingAddress());
        responseDto.setNotes(order.getNotes());
        responseDto.setCreatedAt(order.getCreatedAt());
        responseDto.setUpdatedAt(order.getUpdatedAt());
        return responseDto;
    }

    private OrderItemResponseDto toOrderItemResponseDto(OrderItem item) {
        OrderItemResponseDto dto = new OrderItemResponseDto();
        dto.setId(item.getId());
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }
}
