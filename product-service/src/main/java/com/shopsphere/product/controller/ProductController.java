package com.shopsphere.product.controller;

import com.shopsphere.product.dto.ProductPageResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.product.dto.ProductRequest;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.product.service.ProductService;
import com.shopsphere.product.dto.ReserveStockRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Value("${app.internal-api-key}")
    private String internalApiKey;
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Welcome to ShopSphere";
    }

    @GetMapping
    public ProductPageResponse getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String search) {

        return productService.getAllProducts(
                page, size, sortBy, direction, search);
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse created =
                productService.createProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<String> reserveStock(
            @PathVariable Long id,
            @Valid @RequestBody ReserveStockRequest request) {

        productService.reserveStock(id, request.quantity());

        return ResponseEntity.ok("Stock reserved successfully");
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<String> releaseStock(
            @PathVariable Long id,
            @RequestHeader("X-Internal-Api-Key") String apiKey,
            @Valid @RequestBody ReserveStockRequest request) {

        boolean validKey = StringUtils.hasText(apiKey)
                && MessageDigest.isEqual(
                internalApiKey.getBytes(StandardCharsets.UTF_8),
                apiKey.getBytes(StandardCharsets.UTF_8)
        );

        if (!validKey) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal API key"
            );
        }

        productService.releaseStock(id, request.quantity());

        return ResponseEntity.ok("Stock released successfully");
    }
}
