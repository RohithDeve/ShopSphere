package com.shopsphere.product.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere.product.dto.ProductRequest;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_shouldReturnCreatedProductDetails() {

        // Arrange: prepare input
        ProductRequest request = new ProductRequest(
                "Gaming Laptop",
                new BigDecimal("85000.00"),
                "Electronics",
                true
        );

        // Tell the mock repository how to behave
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: call the service
        ProductResponse response =
                productService.createProduct(request);

        // Assert: verify the result
        assertEquals("Gaming Laptop", response.name());
        assertEquals(
                new BigDecimal("85000.00"),
                response.price()
        );
        assertEquals("Electronics", response.category());
        assertEquals(true, response.available());
    }

    @Test
    void getProductById_whenMissing_shouldThrowNotFound() {

        // Arrange
        when(productRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.getProductById(999L)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Product not found", exception.getReason());
    }
}
