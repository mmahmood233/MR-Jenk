package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.ProductRequestDto;
import com.ecommerce.productservice.dto.ProductResponseDto;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.entity.ProductCategory;
import com.ecommerce.productservice.entity.ProductStatus;
import com.ecommerce.productservice.exception.DuplicateSkuException;
import com.ecommerce.productservice.exception.InsufficientStockException;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.mapper.ProductMapper;
import com.ecommerce.productservice.repository.ProductRepository;
import com.ecommerce.productservice.validator.ProductValidator;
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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductValidator productValidator;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductRequestDto productRequestDto;
    private ProductResponseDto productResponseDto;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setSku("TEST-001");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setCategory(ProductCategory.ELECTRONICS);
        testProduct.setStockQuantity(100);
        testProduct.setBrand("TestBrand");
        testProduct.setStatus(ProductStatus.AVAILABLE);

        productRequestDto = new ProductRequestDto();
        productRequestDto.setName("Test Product");
        productRequestDto.setSku("TEST-001");
        productRequestDto.setPrice(new BigDecimal("99.99"));
        productRequestDto.setCategory(ProductCategory.ELECTRONICS);
        productRequestDto.setStockQuantity(100);
        productRequestDto.setBrand("TestBrand");

        productResponseDto = new ProductResponseDto();
        productResponseDto.setId(1L);
        productResponseDto.setName("Test Product");
        productResponseDto.setSku("TEST-001");
    }

    @Test
    void createProduct_Success() {
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(productMapper.toEntity(any(ProductRequestDto.class))).thenReturn(testProduct);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productMapper.toResponseDto(any(Product.class))).thenReturn(productResponseDto);

        ProductResponseDto result = productService.createProduct(productRequestDto);

        assertNotNull(result);
        assertEquals("TEST-001", result.getSku());
        verify(productValidator).validateProductCreation(productRequestDto);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_DuplicateSku_ThrowsException() {
        when(productRepository.existsBySku(anyString())).thenReturn(true);

        assertThrows(DuplicateSkuException.class, () -> {
            productService.createProduct(productRequestDto);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productMapper.toResponseDto(any(Product.class))).thenReturn(productResponseDto);

        ProductResponseDto result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_NotFound_ThrowsException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(1L);
        });
    }

    @Test
    void reduceStock_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.reduceStock(1L, 10);

        verify(productRepository).save(argThat(product -> 
            product.getStockQuantity() == 90
        ));
    }

    @Test
    void reduceStock_InsufficientStock_ThrowsException() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        assertThrows(InsufficientStockException.class, () -> {
            productService.reduceStock(1L, 200);
        });

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void increaseStock_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        productService.increaseStock(1L, 50);

        verify(productRepository).save(argThat(product -> 
            product.getStockQuantity() == 150
        ));
    }

    @Test
    void isProductAvailable_ReturnsTrue() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        boolean result = productService.isProductAvailable(1L, 50);

        assertTrue(result);
    }

    @Test
    void isProductAvailable_ReturnsFalse() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        boolean result = productService.isProductAvailable(1L, 200);

        assertFalse(result);
    }

    @Test
    void getAvailableProducts_Success() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findByStatus(ProductStatus.AVAILABLE)).thenReturn(products);
        when(productMapper.toResponseDto(any(Product.class))).thenReturn(productResponseDto);

        List<ProductResponseDto> result = productService.getAvailableProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository).findByStatus(ProductStatus.AVAILABLE);
    }
}
