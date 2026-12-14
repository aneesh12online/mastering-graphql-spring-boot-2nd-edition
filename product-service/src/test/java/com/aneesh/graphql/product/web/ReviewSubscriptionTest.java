package com.aneesh.graphql.product.web;

import java.time.Duration;

import com.aneesh.graphql.product.service.ProductService;
import com.aneesh.graphql.product.web.input.ReviewInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

/**
 * Runs the subscription through the GraphQL engine directly, without HTTP or
 * WebSocket.
 */
@SpringBootTest
@AutoConfigureGraphQlTester
class ReviewSubscriptionTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Autowired
    ProductService productService;

    @Test
    void streamsNewReviewsForOneProduct() {
        Flux<String> reviewers = graphQlTester
                .document(
                        """
                                subscription {
                                  reviewAdded(productId: 4) { reviewer rating }
                                }""")
                .executeSubscription()
                .toFlux("reviewAdded.reviewer", String.class);

        StepVerifier.create(reviewers)
                .then(() -> {
                    productService.addReview(5L,
                            new ReviewInput("ignored", 3, "other product"));
                    productService.addReview(4L,
                            new ReviewInput("zoe", 5, "Excellent"));
                })
                .expectNext("zoe")
                .thenCancel()
                .verify(Duration.ofSeconds(5));
    }
}
