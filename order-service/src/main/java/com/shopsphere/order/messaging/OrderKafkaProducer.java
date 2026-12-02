package com.shopsphere.order.messaging;

import tools.jackson.databind.ObjectMapper;
import com.shopsphere.order.event.OrderConfirmedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderKafkaProducer {

    private static final String TOPIC = "order-created";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderKafkaProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendOrderEvent(OrderConfirmedEvent event) {

        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    TOPIC,
                    event.orderId().toString(),
                    message
            ).whenComplete((result, exception) -> {

                if (exception == null) {
                    System.out.println(
                            "Order event published successfully: "
                                    + message
                    );
                } else {
                    System.err.println(
                            "Failed to publish order event: "
                                    + exception.getMessage()
                    );
                }
            });

        } catch (Exception exception) {
            System.err.println(
                    "Failed to serialize order event: "
                            + exception.getMessage()
            );
        }
    }
}