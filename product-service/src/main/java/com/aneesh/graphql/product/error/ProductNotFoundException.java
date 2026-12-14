package com.aneesh.graphql.product.error;

public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Product " + productId + " was not found");
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}
