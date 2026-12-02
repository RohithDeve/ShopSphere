
package com.shopsphere.order.client;

import com.shopsphere.order.dto.PaymentRequest;
import com.shopsphere.order.dto.PaymentResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient paymentRestClient;

    @Value("${app.internal-api-key}")
    private String internalApiKey;

    public PaymentClient(
            @Qualifier("paymentRestClient") RestClient paymentRestClient) {
        this.paymentRestClient = paymentRestClient;
    }

    public PaymentResponse processPayment(PaymentRequest request) {

        return paymentRestClient.post()
                .uri("/api/payments")
                .header("X-Internal-Api-Key", internalApiKey)
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }
}
