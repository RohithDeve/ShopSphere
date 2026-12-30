
package com.shopsphere.cart.controller;

import com.shopsphere.cart.dto.AddToCartRequest;
import com.shopsphere.cart.dto.CartItemResponse;
import com.shopsphere.cart.security.AuthenticatedUser;
import com.shopsphere.cart.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Welcome to ShopSphere Cart Service - CI Test";
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addToCart(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AddToCartRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        return ResponseEntity.ok(
                cartService.addToCart(
                        user.userId(),
                        request,
                        authorizationHeader
                )
        );
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItemResponse>> getCartItems(
            @AuthenticationPrincipal AuthenticatedUser user) {

        return ResponseEntity.ok(
                cartService.getCartItems(user.userId())
        );
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartItemResponse> updateCartItem(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                cartService.updateCartItem(
                        user.userId(),
                        itemId,
                        quantity
                )
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeCartItem(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long itemId) {

        cartService.removeCartItem(
                user.userId(),
                itemId
        );

        return ResponseEntity.noContent().build();
    }
}
