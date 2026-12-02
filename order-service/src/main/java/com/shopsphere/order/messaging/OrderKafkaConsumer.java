package com.shopsphere.order.messaging;

import com.shopsphere.order.event.OrderConfirmedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class OrderKafkaConsumer {

    private final ObjectMapper objectMapper;

    public OrderKafkaConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "order-created",
            groupId = "shopsphere-order-group"
    )
    public void consumeOrderEvent(String message) {

        try {
            OrderConfirmedEvent event =
                    objectMapper.readValue(
                            message,
                            OrderConfirmedEvent.class
                    );

            System.out.println("========== ORDER EVENT RECEIVED ==========");
            System.out.println("Order ID: " + event.orderId());
            System.out.println("User ID: " + event.userId());
            System.out.println("Amount: " + event.totalAmount());
            System.out.println("Status: " + event.status());
            System.out.println("Confirmed At: " + event.confirmedAt());
            System.out.println("==========================================");

        } catch (Exception exception) {
            System.err.println(
                    "Failed to process order event: "
                            + exception.getMessage()
            );
        }
    }
}