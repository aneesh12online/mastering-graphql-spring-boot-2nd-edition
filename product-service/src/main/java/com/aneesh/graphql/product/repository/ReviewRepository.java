package com.aneesh.graphql.product.repository;

import java.util.Collection;
import java.util.List;

import com.aneesh.graphql.product.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);

    List<Review> findByProductIdInOrderByCreatedAtDesc(
            Collection<Long> productIds);
}
