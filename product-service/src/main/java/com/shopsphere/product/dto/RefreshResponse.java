package com.shopsphere.product.dto;

public record RefreshResponse(
        String message,
        String tokenType,
        String accessToken,
        String refreshToken,
        long expiresIn
) {}