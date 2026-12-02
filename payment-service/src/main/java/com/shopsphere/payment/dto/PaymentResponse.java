
package com.shopsphere.payment.dto;

import com.shopsphere.payment.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long orderId,
        Long userId,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime createdAt
) {}
