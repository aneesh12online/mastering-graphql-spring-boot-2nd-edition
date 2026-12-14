package com.aneesh.graphql.product.error;

public class SellerNotFoundException extends RuntimeException {

    public SellerNotFoundException(Long sellerId) {
        super("Seller " + sellerId + " was not found");
    }
}
