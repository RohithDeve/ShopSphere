
package com.shopsphere.order.client;

import com.shopsphere.order.dto.CartItemResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class CartClient {

    private final RestClient cartRestClient;

    public CartClient(
            @Qualifier("cartRestClient") RestClient cartRestClient) {
        this.cartRestClient = cartRestClient;
    }
    public List<CartItemResponse> getCartItems(String authorizationHeader) {

        return cartRestClient.get()
                .uri("/api/cart/items")
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<
                        List<CartItemResponse>>() {});
    }
}
