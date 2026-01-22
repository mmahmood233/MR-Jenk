package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.entity.*;
import com.ecommerce.orderservice.exception.InvalidOrderStateException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.mapper.OrderMapper;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.validator.OrderValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderValidator orderValidator;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private OrderRequestDto orderRequestDto;
    private OrderResponseDto orderResponseDto;
    private ProductDto productDto;

    @BeforeEach
    void setUp() {
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNumber("ORD-123");
        testOrder.setUserId(1L);
        testOrder.setTotalAmount(new BigDecimal("99.99"));
        testOrder.setStatus(OrderStatus.PENDING);
        testOrder.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        testOrder.setPaymentStatus(PaymentStatus.PENDING);
        testOrder.setShippingAddress("123 Test Street");

        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setProductId(1L);
        itemDto.setQuantity(2);

        orderRequestDto = new OrderRequestDto();
        orderRequestDto.setUserId(1L);
        orderRequestDto.setItems(Arrays.asList(itemDto));
        orderRequestDto.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        orderRequestDto.setShippingAddress("123 Test Street");

        orderResponseDto = new OrderResponseDto();
        orderResponseDto.setId(1L);
        orderResponseDto.setOrderNumber("ORD-123");

        productDto = new ProductDto();
        productDto.setId(1L);
        productDto.setName("Test Product");
        productDto.setPrice(new BigDecimal("49.99"));
        productDto.setStockQuantity(100);
    }

    @Test
    void createOrder_Success() {
        when(productServiceClient.getProductById(1L)).thenReturn(productDto);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(orderMapper.toResponseDto(any(Order.class))).thenReturn(orderResponseDto);

        OrderResponseDto result = orderService.createOrder(orderRequestDto);

        assertNotNull(result);
        assertEquals("ORD-123", result.getOrderNumber());
        verify(orderValidator).validateOrderCreation(orderRequestDto);
        verify(productServiceClient).reduceStock(1L, 2);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void getOrderById_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderMapper.toResponseDto(any(Order.class))).thenReturn(orderResponseDto);

        OrderResponseDto result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(orderRepository).findById(1L);
    }

    @Test
    void getOrderById_NotFound_ThrowsException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById(1L);
        });
    }

    @Test
    void confirmOrder_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        orderService.confirmOrder(1L);

        verify(orderRepository).save(argThat(order -> 
            order.getStatus() == OrderStatus.CONFIRMED
        ));
    }

    @Test
    void confirmOrder_InvalidState_ThrowsException() {
        testOrder.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.confirmOrder(1L);
        });
    }

    @Test
    void cancelOrder_Success() {
        OrderItem item = new OrderItem();
        item.setProductId(1L);
        item.setQuantity(2);
        testOrder.addOrderItem(item);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        orderService.cancelOrder(1L);

        verify(productServiceClient).increaseStock(1L, 2);
        verify(orderRepository).save(argThat(order -> 
            order.getStatus() == OrderStatus.CANCELLED
        ));
    }

    @Test
    void cancelOrder_DeliveredOrder_ThrowsException() {
        testOrder.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.cancelOrder(1L);
        });
    }

    @Test
    void getOrdersByUserId_Success() {
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findByUserId(1L)).thenReturn(orders);
        when(orderMapper.toResponseDto(any(Order.class))).thenReturn(orderResponseDto);

        List<OrderResponseDto> result = orderService.getOrdersByUserId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository).findByUserId(1L);
    }
}
