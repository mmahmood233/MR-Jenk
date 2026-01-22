package com.ecommerce.productservice.dto;

import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.entity.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDto {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private BigDecimal price;
    private ProductCategory category;
    private Integer stockQuantity;
    private String brand;
    private String imageUrl;
    private ProductStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
