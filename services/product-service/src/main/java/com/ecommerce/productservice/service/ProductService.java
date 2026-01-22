package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.ProductRequestDto;
import com.ecommerce.productservice.dto.ProductResponseDto;
import com.ecommerce.productservice.dto.ProductUpdateDto;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.entity.ProductStatus;
import com.ecommerce.productservice.exception.DuplicateSkuException;
import com.ecommerce.productservice.exception.InsufficientStockException;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.mapper.ProductMapper;
import com.ecommerce.productservice.repository.ProductRepository;
import com.ecommerce.productservice.validator.ProductValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private static final int LOW_STOCK_THRESHOLD = 10;

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductValidator productValidator;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper, ProductValidator productValidator) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productValidator = productValidator;
    }

    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto requestDto) {
        logger.info("Creating product with SKU: {}", requestDto.getSku());

        productValidator.validateProductCreation(requestDto);

        if (productRepository.existsBySku(requestDto.getSku())) {
            logger.error("SKU already exists: {}", requestDto.getSku());
            throw new DuplicateSkuException("Product with SKU already exists: " + requestDto.getSku());
        }

        Product product = productMapper.toEntity(requestDto);
        updateProductStatus(product);
        
        Product savedProduct = productRepository.save(product);

        logger.info("Product created successfully with ID: {}", savedProduct.getId());
        return productMapper.toResponseDto(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(Long id) {
        logger.info("Fetching product with ID: {}", id);

        Product product = findProductByIdOrThrow(id);
        return productMapper.toResponseDto(product);
    }

    @Transactional(readOnly = true)
    public ProductResponseDto getProductBySku(String sku) {
        logger.info("Fetching product with SKU: {}", sku);

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with SKU: " + sku));

        return productMapper.toResponseDto(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts() {
        logger.info("Fetching all products");

        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> getProductsByCategory(ProductCategory category) {
        logger.info("Fetching products by category: {}", category);

        return productRepository.findByCategory(category)
                .stream()
                .map(productMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAvailableProducts() {
        logger.info("Fetching available products");

        return productRepository.findByStatus(ProductStatus.AVAILABLE)
                .stream()
                .map(productMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> searchProductsByName(String name) {
        logger.info("Searching products by name: {}", name);

        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(productMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> getProductsByBrand(String brand) {
        logger.info("Fetching products by brand: {}", brand);

        return productRepository.findByBrand(brand)
                .stream()
                .map(productMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductUpdateDto updateDto) {
        logger.info("Updating product with ID: {}", id);

        Product product = findProductByIdOrThrow(id);

        productValidator.validateProductUpdate(updateDto);

        updateProductFields(product, updateDto);
        updateProductStatus(product);

        Product updatedProduct = productRepository.save(product);

        logger.info("Product updated successfully with ID: {}", updatedProduct.getId());
        return productMapper.toResponseDto(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        logger.info("Deleting product with ID: {}", id);

        Product product = findProductByIdOrThrow(id);
        product.setStatus(ProductStatus.DISCONTINUED);
        productRepository.save(product);

        logger.info("Product marked as discontinued with ID: {}", id);
    }

    @Transactional
    public void reduceStock(Long productId, Integer quantity) {
        logger.info("Reducing stock for product ID: {} by quantity: {}", productId, quantity);

        Product product = findProductByIdOrThrow(productId);

        if (!canReduceStock(product, quantity)) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        updateProductStatus(product);
        productRepository.save(product);

        logger.info("Stock reduced successfully for product ID: {}", productId);
    }

    @Transactional
    public void increaseStock(Long productId, Integer quantity) {
        logger.info("Increasing stock for product ID: {} by quantity: {}", productId, quantity);

        Product product = findProductByIdOrThrow(productId);
        product.setStockQuantity(product.getStockQuantity() + quantity);
        updateProductStatus(product);
        productRepository.save(product);

        logger.info("Stock increased successfully for product ID: {}", productId);
    }

    @Transactional(readOnly = true)
    public boolean isProductAvailable(Long productId, Integer quantity) {
        Product product = findProductByIdOrThrow(productId);
        return canReduceStock(product, quantity);
    }

    private Product findProductByIdOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
    }

    private void updateProductFields(Product product, ProductUpdateDto updateDto) {
        if (updateDto.getName() != null) {
            product.setName(updateDto.getName());
        }
        if (updateDto.getDescription() != null) {
            product.setDescription(updateDto.getDescription());
        }
        if (updateDto.getPrice() != null) {
            product.setPrice(updateDto.getPrice());
        }
        if (updateDto.getStockQuantity() != null) {
            product.setStockQuantity(updateDto.getStockQuantity());
        }
        if (updateDto.getBrand() != null) {
            product.setBrand(updateDto.getBrand());
        }
        if (updateDto.getImageUrl() != null) {
            product.setImageUrl(updateDto.getImageUrl());
        }
    }

    private void updateProductStatus(Product product) {
        if (product.getStockQuantity() == 0) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        } else if (product.getStockQuantity() < LOW_STOCK_THRESHOLD) {
            logger.warn("Low stock for product ID: {} - Quantity: {}", product.getId(), product.getStockQuantity());
            product.setStatus(ProductStatus.AVAILABLE);
        } else {
            product.setStatus(ProductStatus.AVAILABLE);
        }
    }

    private boolean canReduceStock(Product product, Integer quantity) {
        return product.getStockQuantity() >= quantity && 
               product.getStatus() == ProductStatus.AVAILABLE;
    }
}
