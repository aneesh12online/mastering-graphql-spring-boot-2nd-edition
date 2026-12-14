package com.aneesh.graphql.product.web;

import com.aneesh.graphql.product.domain.Review;
import com.aneesh.graphql.product.service.ReviewEvents;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

@Controller
public class ReviewSubscriptionController {

    private final ReviewEvents reviewEvents;

    public ReviewSubscriptionController(ReviewEvents reviewEvents) {
        this.reviewEvents = reviewEvents;
    }

    @SubscriptionMapping
    public Flux<Review> reviewAdded(@Argument Long productId) {
        return reviewEvents.stream()
                .filter(review -> productId == null
                        || productId.equals(review.getProductId()));
    }
}
