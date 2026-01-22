package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.entity.*;
import com.ecommerce.orderservice.exception.InsufficientStockException;
import com.ecommerce.orderservice.exception.InvalidOrderStateException;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.mapper.OrderMapper;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.validator.OrderValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderValidator orderValidator;
    private final ProductServiceClient productServiceClient;

    public OrderService(OrderRepository orderRepository,
                        OrderMapper orderMapper,
                        OrderValidator orderValidator,
                        ProductServiceClient productServiceClient) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderValidator = orderValidator;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public OrderResponseDto createOrder(OrderRequestDto requestDto) {
        logger.info("Creating order for user ID: {}", requestDto.getUserId());

        orderValidator.validateOrderCreation(requestDto);

        Order order = buildOrder(requestDto);

        processOrderItems(order, requestDto.getItems());

        calculateTotalAmount(order);

        Order savedOrder = orderRepository.save(order);

        logger.info("Order created successfully with order number: {}", savedOrder.getOrderNumber());
        return orderMapper.toResponseDto(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponseDto getOrderById(Long id) {
        logger.info("Fetching order with ID: {}", id);

        Order order = findOrderByIdOrThrow(id);
        return orderMapper.toResponseDto(order);
    }

    @Transactional(readOnly = true)
    public OrderResponseDto getOrderByOrderNumber(String orderNumber) {
        logger.info("Fetching order with order number: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with order number: " + orderNumber));

        return orderMapper.toResponseDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getAllOrders() {
        logger.info("Fetching all orders");

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByUserId(Long userId) {
        logger.info("Fetching orders for user ID: {}", userId);

        return orderRepository.findByUserId(userId)
                .stream()
                .map(orderMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByStatus(OrderStatus status) {
        logger.info("Fetching orders by status: {}", status);

        return orderRepository.findByStatus(status)
                .stream()
                .map(orderMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void confirmOrder(Long orderId) {
        logger.info("Confirming order with ID: {}", orderId);

        Order order = findOrderByIdOrThrow(orderId);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException("Only pending orders can be confirmed");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        logger.info("Order confirmed with ID: {}", orderId);
    }

    @Transactional
    public void processOrder(Long orderId) {
        logger.info("Processing order with ID: {}", orderId);

        Order order = findOrderByIdOrThrow(orderId);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStateException("Only confirmed orders can be processed");
        }

        order.setStatus(OrderStatus.PROCESSING);
        orderRepository.save(order);

        logger.info("Order processing started with ID: {}", orderId);
    }

    @Transactional
    public void shipOrder(Long orderId) {
        logger.info("Shipping order with ID: {}", orderId);

        Order order = findOrderByIdOrThrow(orderId);

        if (order.getStatus() != OrderStatus.PROCESSING) {
            throw new InvalidOrderStateException("Only processing orders can be shipped");
        }

        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);

        logger.info("Order shipped with ID: {}", orderId);
    }

    @Transactional
    public void deliverOrder(Long orderId) {
        logger.info("Delivering order with ID: {}", orderId);

        Order order = findOrderByIdOrThrow(orderId);

        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException("Only shipped orders can be delivered");
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setPaymentStatus(PaymentStatus.COMPLETED);
        orderRepository.save(order);

        logger.info("Order delivered with ID: {}", orderId);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        logger.info("Cancelling order with ID: {}", orderId);

        Order order = findOrderByIdOrThrow(orderId);

        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Cannot cancel delivered or already cancelled orders");
        }

        restoreStock(order);

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        logger.info("Order cancelled with ID: {}", orderId);
    }

    private Order buildOrder(OrderRequestDto requestDto) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUserId(requestDto.getUserId());
        order.setPaymentMethod(requestDto.getPaymentMethod());
        order.setShippingAddress(requestDto.getShippingAddress());
        order.setNotes(requestDto.getNotes());
        return order;
    }

    private void processOrderItems(Order order, List<OrderItemDto> itemDtos) {
        for (OrderItemDto itemDto : itemDtos) {
            ProductDto product = productServiceClient.getProductById(itemDto.getProductId());

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = createOrderItem(product, itemDto.getQuantity());
            order.addOrderItem(orderItem);

            productServiceClient.reduceStock(product.getId(), itemDto.getQuantity());
        }
    }

    private OrderItem createOrderItem(ProductDto product, Integer quantity) {
        OrderItem item = new OrderItem();
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        return item;
    }

    private void calculateTotalAmount(Order order) {
        BigDecimal total = order.getOrderItems().stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            try {
                productServiceClient.increaseStock(item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                logger.error("Failed to restore stock for product ID: {}", item.getProductId(), e);
            }
        }
    }

    private String generateOrderNumber() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + timestamp + "-" + uuid;
    }

    private Order findOrderByIdOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
    }
}
