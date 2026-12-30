package com.shopsphere.product.dto;

public record LoginResponse(
        String message,
        String email,
        String tokenType,
        String accessToken,
        String refreshToken,
        long expiresIn
) {}