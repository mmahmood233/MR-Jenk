package com.ecommerce.productservice.mapper;

import com.ecommerce.productservice.dto.ProductRequestDto;
import com.ecommerce.productservice.dto.ProductResponseDto;
import com.ecommerce.productservice.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDto requestDto) {
        Product product = new Product();
        product.setName(requestDto.getName());
        product.setDescription(requestDto.getDescription());
        product.setSku(requestDto.getSku());
        product.setPrice(requestDto.getPrice());
        product.setCategory(requestDto.getCategory());
        product.setStockQuantity(requestDto.getStockQuantity());
        product.setBrand(requestDto.getBrand());
        product.setImageUrl(requestDto.getImageUrl());
        return product;
    }

    public ProductResponseDto toResponseDto(Product product) {
        ProductResponseDto responseDto = new ProductResponseDto();
        responseDto.setId(product.getId());
        responseDto.setName(product.getName());
        responseDto.setDescription(product.getDescription());
        responseDto.setSku(product.getSku());
        responseDto.setPrice(product.getPrice());
        responseDto.setCategory(product.getCategory());
        responseDto.setStockQuantity(product.getStockQuantity());
        responseDto.setBrand(product.getBrand());
        responseDto.setImageUrl(product.getImageUrl());
        responseDto.setStatus(product.getStatus());
        responseDto.setCreatedAt(product.getCreatedAt());
        responseDto.setUpdatedAt(product.getUpdatedAt());
        return responseDto;
    }
}
