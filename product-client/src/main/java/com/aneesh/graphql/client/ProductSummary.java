package com.aneesh.graphql.client;

/** Only the fields this client needs: GraphQL lets the client choose. */
public record ProductSummary(Long id, String name, double price,
        double totalRating) {
}
