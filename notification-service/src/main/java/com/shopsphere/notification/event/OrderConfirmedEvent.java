
package com.shopsphere.notification.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderConfirmedEvent(
        Long orderId,
        Long userId,
        BigDecimal totalAmount,
        String status,
        LocalDateTime confirmedAt
) {}
