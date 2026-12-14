package com.aneesh.graphql.product;

import java.util.List;
import java.util.Map;

import com.aneesh.graphql.product.inventory.InventoryClient;
import com.aneesh.graphql.product.inventory.StockLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

/**
 * The whole application over HTTP: security, validation, errors and the
 * database.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureHttpGraphQlTester
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProductApiIntegrationTest {

    @Autowired
    HttpGraphQlTester graphQlTester;

    @MockitoBean
    InventoryClient inventory;

    @BeforeEach
    void stock() {
        given(inventory.stockFor(anyLong()))
                .willAnswer(call -> new StockLevel(call.getArgument(0), 5));
    }

    private HttpGraphQlTester as(String user, String password) {
        return graphQlTester.mutate()
                .headers(h -> h.setBasicAuth(user, password)).build();
    }

    @Test
    void readsProductWithSellerReviewsAndStock() {
        graphQlTester.document("""
                query {
                  product(id: 1) {
                    name totalRating reviewCount stock
                    seller { name }
                    reviews { reviewer rating }
                  }
                }
                """)
                .execute()
                .path("product.name").entity(String.class)
                .isEqualTo("Wireless Headphones")
                .path("product.totalRating").entity(Double.class)
                .isEqualTo(4.5)
                .path("product.stock").entity(Integer.class).isEqualTo(5)
                .path("product.seller.name").entity(String.class)
                .isEqualTo("TechWorld")
                .path("product.reviews[*].reviewer").entityList(String.class)
                .containsExactly("tom", "maria");
    }

    @Test
    void stockIsNullWhenInventoryIsDown() {
        given(inventory.stockFor(eq(2L)))
                .willThrow(new ResourceAccessException("Connection refused"));

        graphQlTester.document("query { product(id: 2) { name stock } }")
                .execute()
                .path("product.name").entity(String.class)
                .isEqualTo("Smart Watch")
                .path("product.stock").valueIsNull();
    }

    @Test
    void filtersAndSortsProducts() {
        graphQlTester
                .document(
                        """
                        query {
                          products(filter: {category: ELECTRONICS, maxPrice: 150},
                                   sort: {field: PRICE, direction: DESC}) { name price }
                        }
                        """)
                .execute()
                .path("products[*].name").entityList(String.class)
                .containsExactly("Wireless Headphones", "USB-C Charger");
    }

    @Test
    void pagesThroughProductsWithCursors() {
        String query = """
                query Page($after: String) {
                  productPage(first: 3, after: $after) {
                    edges { cursor node { id name } }
                    pageInfo { hasNextPage endCursor }
                  }
                }
                """;
        String endCursor = graphQlTester.document(query)
                .execute()
                .path("productPage.edges[*].node.id").entityList(String.class)
                .containsExactly("1", "2", "3")
                .path("productPage.pageInfo.hasNextPage")
                .entity(Boolean.class).isEqualTo(true)
                .path("productPage.pageInfo.endCursor").entity(String.class)
                .get();

        graphQlTester.document(query).variable("after", endCursor)
                .execute()
                .path("productPage.edges[*].node.id").entityList(String.class)
                .containsExactly("4", "5", "6");
    }

    @Test
    void anonymousUserCannotAddProduct() {
        graphQlTester
                .document(
                        """
                        mutation {
                          addProduct(input: {name: "Kite", category: TOYS,
                                             price: 15, sellerId: 3}) { id }
                        }
                        """)
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> assertThat(e.getErrorType())
                                .isEqualTo(ErrorType.UNAUTHORIZED)));
    }

    @Test
    void userWithoutAdminRoleIsForbidden() {
        as("user", "password").document("mutation { deleteProduct(id: 3) }")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> assertThat(e.getErrorType())
                                .isEqualTo(ErrorType.FORBIDDEN)));
    }

    @Test
    void adminAddsProduct() {
        as("admin", "admin123")
                .document(
                        """
                        mutation {
                          addProduct(input: {name: "Kite", description: "Delta kite",
                              category: TOYS,
                                             price: 15.5, sellerId: 3}) {
                            id name price totalRating seller { name }
                          }
                        }
                        """)
                .execute()
                .path("addProduct.id").entity(String.class).isEqualTo("9")
                .path("addProduct.price").entity(Double.class).isEqualTo(15.5)
                .path("addProduct.totalRating").entity(Double.class)
                .isEqualTo(0.0)
                .path("addProduct.seller.name").entity(String.class)
                .isEqualTo("HomeNest");
    }

    @Test
    void invalidInputIsReportedField() {
        as("admin", "admin123")
                .document(
                        """
                        mutation {
                          addProduct(input: {name: " ", category: TOYS,
                                             price: -1, sellerId: 3}) { id }
                        }
                        """)
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> {
                            assertThat(e.getErrorType())
                                    .isEqualTo(ErrorType.BAD_REQUEST);
                            assertThat(e.getMessage())
                                    .isEqualTo("Invalid input");
                            @SuppressWarnings("unchecked")
                            var violations =
                                    (List<Map<String, String>>) e
                                    .getExtensions().get("violations");
                            assertThat(violations)
                                    .extracting(v -> v.get("field"))
                                    .containsExactlyInAnyOrder("name",
                                            "price");
                        }));
    }

    @Test
    void partialUpdateChangesOnlyTheFieldsSent() {
        as("admin", "admin123")
                .document(
                        """
                        mutation {
                          updateProduct(id: 6, input: {price: 14.0, description: null}) {
                          name price description } }
                        """)
                .execute()
                .path("updateProduct.name").entity(String.class)
                .isEqualTo("Ceramic Coffee Mug")
                .path("updateProduct.price").entity(Double.class)
                .isEqualTo(14.0)
                .path("updateProduct.description").valueIsNull();
    }

    @Test
    void updatingUnknownProductGivesNotFound() {
        as("admin", "admin123").document(
                """
                        mutation {
                          updateProduct(id: 404, input: {price: 1}) { id }
                        }""")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> {
                            assertThat(e.getErrorType())
                                    .isEqualTo(ErrorType.NOT_FOUND);
                            assertThat(e.getMessage())
                                    .isEqualTo("Product 404 was not found");
                            assertThat(e.getExtensions())
                                    .containsEntry("productId", 404);
                        }));
    }

    @Test
    void addingReviewUpdatesTheRating() {
        as("user", "password")
                .document(
                        """
                        mutation {
                          addReview(productId: 2,
                              input: {reviewer: "neo", rating: 5, comment: "Love it"}) {
                          rating product { totalRating reviewCount } } }
                        """)
                .execute()
                .path("addReview.rating").entity(Integer.class).isEqualTo(5)
                .path("addReview.product.totalRating").entity(Double.class)
                .isEqualTo(4.5)
                .path("addReview.product.reviewCount").entity(Integer.class)
                .isEqualTo(2);
    }

    @Test
    void sellerEmailIsOnlyVisibleToAdmins() {
        String query = "query { seller(id: 1) { name email } }";
        graphQlTester.document(query)
                .execute()
                .errors()
                .expect(e -> e.getErrorType() == ErrorType.UNAUTHORIZED)
                .verify()
                .path("seller.name").entity(String.class)
                .isEqualTo("TechWorld")
                .path("seller.email").valueIsNull();

        as("admin", "admin123").document(query)
                .execute()
                .path("seller.email").entity(String.class)
                .isEqualTo("sales@techworld.example");
    }

    @Test
    void loginReturnsJwtThatAuthorizesMutations() {
        String token = graphQlTester
                .document(
                        """
                        mutation {
                          login(username: "admin", password: "admin123") {
                            token expiresAt
                          }
                        }
                        """)
                .execute()
                .path("login.token").entity(String.class).get();

        graphQlTester.mutate().headers(h -> h.setBearerAuth(token)).build()
                .document("mutation { deleteProduct(id: 8) }")
                .execute()
                .path("deleteProduct").entity(Boolean.class).isEqualTo(true);
    }

    @Test
    void wrongPasswordGivesUnauthorizedError() {
        graphQlTester.document(
                """
                        mutation {
                          login(username: "admin", password: "nope") { token }
                        }""")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> assertThat(e.getMessage())
                                .isEqualTo("Wrong user name or password")));
    }

    @Test
    void tooDeepQueryIsRejected() {
        graphQlTester
                .document(
                        """
                        query { product(id: 1) { reviews { product { reviews { product { reviews {
                          product { reviews { product { name } } } } } } } } } }
                        """)
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).singleElement()
                        .satisfies(e -> assertThat(e.getMessage())
                                .contains("maximum query depth")));
    }
}
