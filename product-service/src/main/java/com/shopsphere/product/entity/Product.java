
package com.shopsphere.product.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private boolean available;

    @Column(nullable = false)
    private int stockQuantity;

    @Version
    private Long version;
    
    protected Product() {
        // Required by JPA
    }

    public Product(String name, BigDecimal price,
                   String category, boolean available,
                   int stockQuantity) {

        this.name = name;
        this.price = price;
        this.category = category;
        this.available = available && stockQuantity > 0;
        this.stockQuantity = stockQuantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public boolean isAvailable() {
        return available;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void update(String name, BigDecimal price,
                       String category, boolean available,
                       int stockQuantity) {

        this.name = name;
        this.price = price;
        this.category = category;
        this.available = available;
        this.stockQuantity = stockQuantity;
    }
}
