package com.aneesh.graphql.product.repository;

import java.math.BigDecimal;

import com.aneesh.graphql.product.domain.Category;
import com.aneesh.graphql.product.domain.Product;
import org.springframework.data.jpa.domain.Specification;

/** Small, reusable filter pieces. A null value means "no filter". */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> nameContains(String text) {
        return (root, query, cb) -> text == null
                ? null
                : cb.like(cb.lower(root.get("name")),
                        "%" + text.toLowerCase() + "%");
    }

    public static Specification<Product> inCategory(Category category) {
        return (root, query, cb) -> category == null
                ? null
                : cb.equal(root.get("category"), category);
    }

    public static Specification<Product> priceBetween(BigDecimal min,
            BigDecimal max) {
        return (root, query, cb) -> {
            if (min == null && max == null) {
                return null;
            }
            if (min == null) {
                return cb.lessThanOrEqualTo(root.get("price"), max);
            }
            if (max == null) {
                return cb.greaterThanOrEqualTo(root.get("price"), min);
            }
            return cb.between(root.get("price"), min, max);
        };
    }

    public static Specification<Product> ratingAtLeast(Double minRating) {
        return (root, query, cb) -> minRating == null
                ? null
                : cb.greaterThanOrEqualTo(root.get("totalRating"), minRating);
    }
}
