
package com.shopsphere.notification.messaging;

import com.shopsphere.notification.event.OrderConfirmedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class OrderEventConsumer {

    private final ObjectMapper objectMapper;

    public OrderEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "order-created",
            groupId = "shopsphere-notification-group"
    )
    public void consumeOrderEvent(String message) {

        try {
            OrderConfirmedEvent event =
                    objectMapper.readValue(
                            message,
                            OrderConfirmedEvent.class
                    );

            System.out.println("===== NOTIFICATION SERVICE =====");
            System.out.println("Order ID: " + event.orderId());
            System.out.println("User ID: " + event.userId());
            System.out.println("Amount: " + event.totalAmount());
            System.out.println("Status: " + event.status());
            System.out.println("Confirmed At: " + event.confirmedAt());
            System.out.println("Sending order confirmation notification...");
            System.out.println("================================");

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to process order event", exception
            );
        }
    }
}
