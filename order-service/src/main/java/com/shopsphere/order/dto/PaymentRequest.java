
package com.shopsphere.order.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        Long orderId,
        Long userId,
        BigDecimal amount,
        boolean simulateFailure
) {}
