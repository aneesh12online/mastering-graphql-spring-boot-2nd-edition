package com.aneesh.graphql.product.web.input;

import java.math.BigDecimal;

import com.aneesh.graphql.product.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductInput(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String description,
        @NotNull Category category,
        @NotNull @Positive BigDecimal price,
        @NotNull Long sellerId) {
}
