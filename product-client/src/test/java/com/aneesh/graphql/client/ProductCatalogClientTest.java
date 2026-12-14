package com.aneesh.graphql.client;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * The client is tested against a mock server: no product-service needs to
 * run.
 */
@RestClientTest(ProductCatalogClient.class)
@ActiveProfiles("test")
@EnableConfigurationProperties(ProductClientProperties.class)
class ProductCatalogClientTest {

    @Autowired
    ProductCatalogClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void readsProductsOfOneCategory() {
        server.expect(requestTo("http://localhost:8080/graphql"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(org.hamcrest.Matchers
                        .containsString("\"category\":\"BOOKS\"")))
                .andRespond(withSuccess(
                        """
                        {"data":{"products":[
                          {"id":"4","name":"GraphQL in Practice",
                           "price":34.9,"totalRating":5.0},
                          {"id":"5","name":"The Java Cookbook",
                           "price":44.0,"totalRating":0.0}]}}
                        """,
                        MediaType.APPLICATION_JSON));

        assertThat(client.productsIn("BOOKS"))
                .extracting(ProductSummary::name)
                .containsExactly("GraphQL in Practice", "The Java Cookbook");
    }

    @Test
    void returnsNullForMissingProduct() {
        server.expect(requestTo("http://localhost:8080/graphql"))
                .andRespond(withSuccess("{\"data\":{\"product\":null}}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.product(99)).isNull();
    }
}
