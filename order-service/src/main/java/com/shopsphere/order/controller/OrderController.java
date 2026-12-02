
package com.shopsphere.order.controller;

import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.order.security.AuthenticatedUser;
import com.shopsphere.order.service.OrderService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String authorizationHeader,
            @RequestHeader("Idempotency-Key")
            String idempotencyKey) {

        System.out.println(
                "Order request handled by thread: "
                        + Thread.currentThread().getName()
        );

        OrderResponse response = orderService.createOrder(
                user.userId(),
                authorizationHeader,
                idempotencyKey
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}
