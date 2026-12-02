package com.shopsphere.cart.security;

public record AuthenticatedUser(
        Long userId,
        String email
) {
}