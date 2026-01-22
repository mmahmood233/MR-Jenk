package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.ProductDto;
import com.ecommerce.orderservice.exception.ProductServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ProductServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceClient.class);

    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductServiceClient(RestTemplate restTemplate,
                                @Value("${external.services.product-service.url}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    public ProductDto getProductById(Long productId) {
        try {
            logger.info("Fetching product details for ID: {}", productId);
            String url = productServiceUrl + "/api/products/" + productId;
            return restTemplate.getForObject(url, ProductDto.class);
        } catch (Exception e) {
            logger.error("Failed to fetch product details for ID: {}", productId, e);
            throw new ProductServiceException("Failed to fetch product details: " + e.getMessage());
        }
    }

    public void reduceStock(Long productId, Integer quantity) {
        try {
            logger.info("Reducing stock for product ID: {} by quantity: {}", productId, quantity);
            String url = productServiceUrl + "/api/products/" + productId + "/reduce-stock?quantity=" + quantity;
            restTemplate.patchForObject(url, null, Void.class);
        } catch (Exception e) {
            logger.error("Failed to reduce stock for product ID: {}", productId, e);
            throw new ProductServiceException("Failed to reduce stock: " + e.getMessage());
        }
    }

    public void increaseStock(Long productId, Integer quantity) {
        try {
            logger.info("Increasing stock for product ID: {} by quantity: {}", productId, quantity);
            String url = productServiceUrl + "/api/products/" + productId + "/increase-stock?quantity=" + quantity;
            restTemplate.patchForObject(url, null, Void.class);
        } catch (Exception e) {
            logger.error("Failed to increase stock for product ID: {}", productId, e);
            throw new ProductServiceException("Failed to increase stock: " + e.getMessage());
        }
    }
}
