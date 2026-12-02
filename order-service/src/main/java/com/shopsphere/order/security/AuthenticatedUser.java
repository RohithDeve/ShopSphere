
package com.shopsphere.order.security;

public record AuthenticatedUser(
        Long userId,
        String email
) {}
