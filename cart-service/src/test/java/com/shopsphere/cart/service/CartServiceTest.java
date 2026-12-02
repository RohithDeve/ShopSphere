
package com.shopsphere.cart.service;

import com.shopsphere.cart.client.ProductClient;
import com.shopsphere.cart.dto.AddToCartRequest;
import com.shopsphere.cart.dto.CartItemResponse;
import com.shopsphere.cart.dto.ProductResponse;
import com.shopsphere.cart.entity.CartItem;
import com.shopsphere.cart.exception.ProductUnavailableException;
import com.shopsphere.cart.repository.CartItemRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private CartService cartService;

    @Test
    void addToCart_shouldSaveNewCartItem() {

        // Arrange: prepare test data
        Long userId = 101L;
        Long productId = 10L;
        String token = "Bearer test-token";

        AddToCartRequest request =
                new AddToCartRequest(productId, 2);

        ProductResponse product = new ProductResponse(
                productId,
                "Keyboard",
                new BigDecimal("1500.00"),
                "Electronics",
                true
        );

        when(productClient.getProductById(productId, token))
                .thenReturn(product);

        when(cartItemRepository
                .findByUserIdAndProductId(userId, productId))
                .thenReturn(Optional.empty());

        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: execute the method being tested
        CartItemResponse response = cartService.addToCart(
                userId,
                request,
                token
        );

        // Assert: verify the result
        assertNotNull(response);
        assertEquals(userId, response.getUserId());
        assertEquals(productId, response.getProductId());
        assertEquals(2, response.getQuantity());

        // Verify that dependencies were called
        verify(productClient).getProductById(productId, token);

        verify(cartItemRepository)
                .findByUserIdAndProductId(userId, productId);

        verify(cartItemRepository).save(any(CartItem.class));
    }


    @Test
    void addToCart_shouldIncreaseQuantityForExistingItem() {

        Long userId = 101L;
        Long productId = 10L;
        String token = "Bearer test-token";

        AddToCartRequest request =
                new AddToCartRequest(productId, 3);

        ProductResponse product = new ProductResponse(
                productId,
                "Keyboard",
                new BigDecimal("1500.00"),
                "Electronics",
                true
        );

        CartItem existingItem = new CartItem();
        existingItem.setId(1L);
        existingItem.setUserId(userId);
        existingItem.setProductId(productId);
        existingItem.setQuantity(2);

        when(productClient.getProductById(productId, token))
                .thenReturn(product);

        when(cartItemRepository.findByUserIdAndProductId(
                userId, productId))
                .thenReturn(Optional.of(existingItem));

        when(cartItemRepository.save(any(CartItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse response = cartService.addToCart(
                userId, request, token
        );

        assertEquals(5, response.getQuantity());
        assertEquals(userId, response.getUserId());
        assertEquals(productId, response.getProductId());

        verify(cartItemRepository).save(existingItem);
    }

}
