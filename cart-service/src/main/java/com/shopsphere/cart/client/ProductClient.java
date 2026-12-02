
package com.shopsphere.cart.client;

import com.shopsphere.cart.dto.ProductResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.shopsphere.cart.exception.ProductNotFoundException;
import com.shopsphere.cart.exception.ProductServiceException;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Component
public class ProductClient {

    private final RestClient productRestClient;

    public ProductClient(RestClient productRestClient) {
        this.productRestClient = productRestClient;
    }

    @CircuitBreaker(
            name = "productService",
            fallbackMethod = "productServiceFallback"
    )
    public ProductResponse getProductById(
            Long productId,
            String authorizationHeader) {

        try {

            return productRestClient.get()
                    .uri("/api/products/{id}", productId)
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(ProductResponse.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId
            );

        } catch (HttpClientErrorException.Unauthorized ex) {

            throw new ProductServiceException(
                    "Product Service rejected the authentication token"
            );

        } catch (RestClientResponseException ex) {

            throw new ProductServiceException(
                    "Product Service returned an error: " + ex.getStatusCode()
            );

        } catch (ResourceAccessException ex) {

            throw new ProductServiceException(
                    "Unable to connect to Product Service"
            );
        }
    }

    public ProductResponse productServiceFallback(
            Long productId,
            String authorizationHeader,
            Throwable ex) {

        throw new ProductServiceException(
                "Product Service is temporarily unavailable. Please try again later."
        );
    }
}
