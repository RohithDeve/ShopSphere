package com.shopsphere.order.dto;

public record CartItemResponse(
        Long id,
        Long userId,
        Long productId,
        Integer quantity
) {
}