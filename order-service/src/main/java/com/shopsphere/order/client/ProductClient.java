
package com.shopsphere.order.client;

import com.shopsphere.order.dto.ProductResponse;
import com.shopsphere.order.dto.ReserveStockRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import com.shopsphere.order.exception.InsufficientStockException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
@Component
public class ProductClient {

    private final RestClient productRestClient;

    @Value("${app.internal-api-key}")
    private String internalApiKey;

    public ProductClient(
            @Qualifier("productRestClient") RestClient productRestClient) {
        this.productRestClient = productRestClient;
    }

    public ProductResponse getProductById(
            Long productId, String authorizationHeader) {

        return productRestClient.get()
                .uri("/api/products/{id}", productId)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .body(ProductResponse.class);
    }

    public void reserveStock(
            Long productId,
            int quantity,
            String authorizationHeader) {

        try {
            productRestClient.post()
                    .uri("/api/products/{id}/reserve", productId)
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .body(new ReserveStockRequest(quantity))
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.Conflict ex) {

            throw new InsufficientStockException(
                    "Insufficient stock for product ID: " + productId
            );
        }
    }
    public void releaseStock(
            Long productId,
            int quantity) {

        productRestClient.post()
                .uri("/api/products/{id}/release", productId)
                .header("X-Internal-Api-Key", internalApiKey)
                .body(new ReserveStockRequest(quantity))
                .retrieve()
                .toBodilessEntity();
    }
}
