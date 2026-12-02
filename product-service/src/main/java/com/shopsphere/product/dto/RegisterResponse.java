package com.shopsphere.product.dto;

public record RegisterResponse(
        Long id,
        String name,
        String email,
        String role
) {}
