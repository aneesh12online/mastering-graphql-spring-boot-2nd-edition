package com.aneesh.graphql.product.service;

import com.aneesh.graphql.product.domain.Review;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/** An in-memory event bus: addReview publishes, subscriptions listen. */
@Component
public class ReviewEvents {

    private final Sinks.Many<Review> sink = Sinks.many().multicast()
            .directBestEffort();

    public void publish(Review review) {
        sink.tryEmitNext(review);
    }

    public Flux<Review> stream() {
        return sink.asFlux();
    }
}
