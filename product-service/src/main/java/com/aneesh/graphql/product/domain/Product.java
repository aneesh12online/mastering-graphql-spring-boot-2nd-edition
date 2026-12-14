package com.aneesh.graphql.product.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private Category category;

    private BigDecimal price;

    // The seller is referenced by id; GraphQL resolves Product.seller on
    // demand.
    private Long sellerId;

    private double totalRating;

    private int reviewCount;

    protected Product() {
    }

    public Product(String name, String description, Category category,
            BigDecimal price, Long sellerId) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.sellerId = sellerId;
    }

    /**
     * Adds one rating to the running average, rounded to one decimal place.
     */
    public void addRating(int rating) {
        double sum = totalRating * reviewCount + rating;
        reviewCount++;
        totalRating = BigDecimal.valueOf(sum / reviewCount)
                .setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }
    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    public Long getSellerId() {
        return sellerId;
    }
    public double getTotalRating() {
        return totalRating;
    }
    public int getReviewCount() {
        return reviewCount;
    }
}
