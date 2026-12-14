package com.aneesh.graphql.product.web;

import java.math.BigDecimal;
import java.util.List;

import com.aneesh.graphql.product.domain.Category;
import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.error.GraphQlErrorHandler;
import com.aneesh.graphql.product.error.ProductNotFoundException;
import com.aneesh.graphql.product.config.GraphQlConfig;
import com.aneesh.graphql.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

/**
 * A slice test: only the GraphQL layer and ProductController; the service is
 * a mock.
 */
@GraphQlTest(ProductController.class)
@Import({GraphQlConfig.class, GraphQlErrorHandler.class})
class ProductControllerTest {

    @Autowired
    GraphQlTester graphQlTester;

    @MockitoBean
    ProductService productService;

    @Test
    void returnsOneProduct() {
        given(productService.findById(1L)).willReturn(
                new Product("Wireless Headphones", "Over-ear",
                        Category.ELECTRONICS, new BigDecimal("129.99"), 1L));

        graphQlTester.document("""
                query { product(id: 1) { name category price } }
                """)
                .execute()
                .path("product.name").entity(String.class)
                .isEqualTo("Wireless Headphones")
                .path("product.category").entity(String.class)
                .isEqualTo("ELECTRONICS")
                .path("product.price").entity(Double.class).isEqualTo(129.99);
    }

    @Test
    void returnsNullForUnknownProduct() {
        given(productService.findById(99L))
                .willThrow(new ProductNotFoundException(99L));

        graphQlTester.document("query { product(id: 99) { name } }")
                .execute()
                .path("product").valueIsNull();
    }

    @Test
    void passesFilterAndSortToTheService() {
        given(productService.search(any(), any())).willReturn(List.of(
                new Product("Desk Lamp", null, Category.HOME,
                        new BigDecimal("27.75"), 3L)));

        graphQlTester
                .document(
                        """
                        query {
                          products(filter: {category: HOME},
                              sort: {field: PRICE, direction: DESC}) { name }
                        }
                        """)
                .execute()
                .path("products[*].name").entityList(String.class)
                .containsExactly("Desk Lamp");
    }
}
