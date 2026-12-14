package com.aneesh.graphql.product.web.input;

import java.math.BigDecimal;

import com.aneesh.graphql.product.domain.Category;

public record ProductFilter(
        String nameContains,
        Category category,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Double minRating) {
}
