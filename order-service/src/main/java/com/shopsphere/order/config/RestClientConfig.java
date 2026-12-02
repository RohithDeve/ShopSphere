package com.shopsphere.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient cartRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:8081")
                .build();
    }

    @Bean
    public RestClient productRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:8080")
                .build();
    }
    @Bean
    public RestClient paymentRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:8083")
                .build();
    }
}