package com.shopsphere.product.service;

import com.shopsphere.product.dto.ProductPageResponse;
import com.shopsphere.product.dto.ProductRequest;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.product.entity.Product;
import com.shopsphere.product.exception.InsufficientStockException;
import com.shopsphere.product.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
@Service
public class ProductService {

   private final ProductRepository productRepository;

   public ProductService(ProductRepository productRepository){
       this.productRepository=productRepository;
   }

    @Transactional(readOnly = true)
    public ProductPageResponse getAllProducts(
            int page,
            int size,
            String sortBy,
            String direction,
            String search) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be zero or greater");
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100");
        }

        if (sortBy == null ||
                !List.of("id", "name", "price",
                        "category", "available",
                        "stockQuantity").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Product> productPage;

        if (search == null || search.isBlank()) {
            productPage = productRepository.findAll(pageable);
        } else {
            productPage = productRepository
                    .findByNameContainingIgnoreCase(
                            search.trim(), pageable);
        }

        List<ProductResponse> products = productPage
                .getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return new ProductPageResponse(
                products,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isFirst(),
                productPage.isLast()
        );
    }
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        return toResponse(product);
    }
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        Product product = new Product(
                request.name(),
                request.price(),
                request.category(),
                request.available(),
                request.stockQuantity()
        );

        Product savedProduct = productRepository.save(product);

        return toResponse(savedProduct);
    }

    @Transactional
    public ProductResponse updateProduct(
            Long id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        product.update(
                request.name(),
                request.price(),
                request.category(),
                request.available(),
                request.stockQuantity()
        );

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found");
        }

        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory(),
                product.isAvailable(),
                product.getStockQuantity()
        );
    }

    @Transactional
    public void reserveStock(Long productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        int updatedRows =
                productRepository.reserveStock(productId, quantity);

        if (updatedRows == 0) {
            throw new InsufficientStockException(
                    "Insufficient stock or product unavailable"
            );
        }
    }
    @Transactional
    public void releaseStock(Long productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        int updatedRows =
                productRepository.releaseStock(productId, quantity);

        if (updatedRows == 0) {
            throw new RuntimeException(
                    "Unable to release stock for product ID: " + productId
            );
        }
    }

    @Transactional
    public Product getProductWithLock(Long productId) {

        Product product = productRepository
                .findByIdWithLock(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        System.out.println(
                "Locked product by thread: "
                        + Thread.currentThread().getName()
        );

        return product;
    }
}
