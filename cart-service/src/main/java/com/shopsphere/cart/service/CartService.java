
package com.shopsphere.cart.service;

import com.shopsphere.cart.dto.AddToCartRequest;
import com.shopsphere.cart.dto.CartItemResponse;
import com.shopsphere.cart.dto.ProductResponse;
import com.shopsphere.cart.entity.CartItem;
import com.shopsphere.cart.exception.ProductUnavailableException;
import com.shopsphere.cart.repository.CartItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.shopsphere.cart.client.ProductClient;
@Service
public class CartService {

    private final CartItemRepository cartItemRepository;

    private final ProductClient productClient;

    public CartService(
            CartItemRepository cartItemRepository,
            ProductClient productClient) {

        this.cartItemRepository = cartItemRepository;
        this.productClient = productClient;
    }



    @Transactional
    public CartItemResponse addToCart(
            Long userId,
            AddToCartRequest request,
            String authorizationHeader) {

        ProductResponse product = productClient.getProductById(
                request.productId(),
                authorizationHeader
        );

        if (!product.available()) {
            throw new ProductUnavailableException(
                    "Product is currently unavailable"
            );
        }

        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(userId, request.productId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUserId(userId);
                    newItem.setProductId(request.productId());
                    newItem.setQuantity(0);
                    return newItem;
                });

        cartItem.setQuantity(
                cartItem.getQuantity() + request.quantity()
        );

        CartItem savedItem = cartItemRepository.save(cartItem);

        return mapToResponse(savedItem);
    }


    @Transactional(readOnly = true)
    public List<CartItemResponse> getCartItems(Long userId) {

        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByIdAsc(userId);

        return cartItems.stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getUserId(),
                        item.getProductId(),
                        item.getQuantity()
                ))
                .toList();
    }

    @Transactional
    public CartItemResponse updateCartItem(
            Long userId,
            Long itemId,
            Integer quantity) {

        CartItem cartItem = cartItemRepository
                .findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Cart item not found"
                ));

        cartItem.setQuantity(quantity);

        CartItem updatedItem = cartItemRepository.save(cartItem);

        return new CartItemResponse(
                updatedItem.getId(),
                updatedItem.getUserId(),
                updatedItem.getProductId(),
                updatedItem.getQuantity()
        );
    }

    @Transactional
    public void removeCartItem(Long userId, Long itemId) {

        CartItem cartItem = cartItemRepository
                .findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Cart item not found"
                ));

        cartItemRepository.delete(cartItem);
    }
    private CartItemResponse mapToResponse(CartItem cartItem) {

        return new CartItemResponse(
                cartItem.getId(),
                cartItem.getUserId(),
                cartItem.getProductId(),
                cartItem.getQuantity()
        );
    }
}
