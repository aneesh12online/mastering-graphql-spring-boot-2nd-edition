package com.aneesh.graphql.client;

import java.util.List;

import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductCatalogClient {

    private final HttpSyncGraphQlClient graphQlClient;

    public ProductCatalogClient(RestClient.Builder builder,
            ProductClientProperties properties) {
        RestClient restClient = builder.baseUrl(properties.url()).build();
        this.graphQlClient = HttpSyncGraphQlClient.create(restClient);
    }

    /**
     * Runs the query in
     * src/main/resources/graphql-documents/productsInCategory.graphql.
     */
    public List<ProductSummary> productsIn(String category) {
        return graphQlClient.documentName("productsInCategory")
                .variable("category", category)
                .retrieveSync("products")
                .toEntityList(ProductSummary.class);
    }

    /** An inline document; returns null when the product does not exist. */
    public ProductSummary product(long id) {
        return graphQlClient
                .document(
                        """
                        query One($id: ID!) {
                          product(id: $id) { id name price totalRating }
                        }
                        """)
                .variable("id", id)
                .retrieveSync("product")
                .toEntity(ProductSummary.class);
    }
}
