
package com.shopsphere.order.service;

import com.shopsphere.order.client.CartClient;
import com.shopsphere.order.client.PaymentClient;
import com.shopsphere.order.client.ProductClient;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderItem;
import com.shopsphere.order.entity.OrderStatus;
import com.shopsphere.order.event.OrderConfirmedEvent;
import com.shopsphere.order.messaging.OrderKafkaProducer;
import com.shopsphere.order.repository.OrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;
    private final OrderKafkaProducer orderKafkaProducer;

    public OrderService(
            OrderRepository orderRepository,
            CartClient cartClient,
            ProductClient productClient,
            PaymentClient paymentClient,
            OrderKafkaProducer orderKafkaProducer) {

        this.orderRepository = orderRepository;
        this.cartClient = cartClient;
        this.productClient = productClient;
        this.paymentClient = paymentClient;
        this.orderKafkaProducer = orderKafkaProducer;

    }

    public OrderResponse createOrder(
            Long userId,
            String authorizationHeader,
            String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key header is required"
            );
        }

        // 1. Check idempotency
        Order existingOrder = orderRepository
                .findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .orElse(null);

        if (existingOrder != null) {
            return mapToResponse(existingOrder);
        }

        // 2. Fetch cart
        List<CartItemResponse> cartItems =
                cartClient.getCartItems(authorizationHeader);

        if (cartItems == null || cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create order because cart is empty"
            );
        }

        // 3. Prepare order and calculate total
        Order order = new Order();
        order.setUserId(userId);
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemResponse cartItem : cartItems) {

            ProductResponse product = productClient.getProductById(
                    cartItem.productId(), authorizationHeader);

            if (!product.available()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product is unavailable: " + product.name()
                );
            }

            if (product.stockQuantity() < cartItem.quantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: " + product.name()
                );
            }

            BigDecimal subtotal = product.price().multiply(
                    BigDecimal.valueOf(cartItem.quantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setProductName(product.name());
            orderItem.setUnitPrice(product.price());
            orderItem.setQuantity(cartItem.quantity());
            orderItem.setSubtotal(subtotal);

            order.addItems(orderItem);
            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount);

        // 4. Save PENDING order before external service calls
        Order savedOrder = orderRepository.saveAndFlush(order);

        // Keep track of successfully reserved stock
        List<CartItemResponse> reservedItems = new ArrayList<>();

        // 5. Reserve inventory
        try {

            for (CartItemResponse cartItem : cartItems) {

                productClient.reserveStock(
                        cartItem.productId(),
                        cartItem.quantity(),
                        authorizationHeader
                );

                reservedItems.add(cartItem);
            }

        } catch (RuntimeException ex) {

            compensateStock(savedOrder, reservedItems, ex);
            throw ex;
        }

        // 6. Process payment
        PaymentRequest paymentRequest = new PaymentRequest(
                savedOrder.getId(),
                userId,
                savedOrder.getTotalAmount(),
                false
        );

        PaymentResponse paymentResponse =
                paymentClient.processPayment(paymentRequest);

        if (paymentResponse == null ||
                !"SUCCESS".equals(paymentResponse.status())) {

            ResponseStatusException paymentFailure =
                    new ResponseStatusException(
                            HttpStatus.PAYMENT_REQUIRED,
                            "Payment failed for order: " + savedOrder.getId()
                    );

            compensateStock(savedOrder, reservedItems, paymentFailure);

            throw paymentFailure;
        }

        // 7. Payment successful: confirm order
        savedOrder.setStatus(OrderStatus.CONFIRMED);

        Order confirmedOrder = orderRepository.saveAndFlush(savedOrder);
        // 8. Publish order confirmation event to Kafka
        OrderConfirmedEvent event = new OrderConfirmedEvent(
                confirmedOrder.getId(),
                confirmedOrder.getUserId(),
                confirmedOrder.getTotalAmount(),
                confirmedOrder.getStatus().name(),
                LocalDateTime.now()
        );
        orderKafkaProducer.sendOrderEvent(event);

        return mapToResponse(confirmedOrder);
    }

    // Stock compensation helper
    private void compensateStock(
            Order order,
            List<CartItemResponse> reservedItems,
            RuntimeException originalException) {

        boolean compensationSucceeded = true;

        for (CartItemResponse item : reservedItems) {

            try {
                productClient.releaseStock(
                        item.productId(),
                        item.quantity()
                );

            } catch (RuntimeException releaseException) {

                originalException.addSuppressed(releaseException);
                compensationSucceeded = false;
            }
        }

        // Cancel only when all stock releases succeeded
        if (compensationSucceeded) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.saveAndFlush(order);
        }
    }


    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> itemResponses =
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProductId(),
                                item.getProductName(),
                                item.getUnitPrice(),
                                item.getQuantity(),
                                item.getSubtotal()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses
        );
    }
}
