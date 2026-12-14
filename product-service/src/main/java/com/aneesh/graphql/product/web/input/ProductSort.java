package com.aneesh.graphql.product.web.input;

import org.springframework.data.domain.Sort;

public record ProductSort(ProductSortField field, Sort.Direction direction) {

    public enum ProductSortField {
        NAME("name"), PRICE("price"), RATING("totalRating");

        private final String property;

        ProductSortField(String property) {
            this.property = property;
        }
    }

    /**
     * Converts the GraphQL sort input into a Spring Data Sort, with id as a
     * tie-breaker.
     */
    public Sort toSort() {
        Sort.Direction dir = direction == null
                ? Sort.Direction.ASC
                : direction;
        return Sort.by(dir, field.property).and(Sort.by("id"));
    }
}
