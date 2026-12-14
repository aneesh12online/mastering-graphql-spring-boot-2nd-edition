package com.aneesh.graphql.product.domain;

import java.time.OffsetDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private String reviewer;

    private int rating;

    private String comment;

    private OffsetDateTime createdAt;

    protected Review() {
    }

    public Review(Long productId, String reviewer, int rating, String comment,
            OffsetDateTime createdAt) {
        this.productId = productId;
        this.reviewer = reviewer;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }
    public Long getProductId() {
        return productId;
    }
    public String getReviewer() {
        return reviewer;
    }
    public int getRating() {
        return rating;
    }
    public String getComment() {
        return comment;
    }
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
