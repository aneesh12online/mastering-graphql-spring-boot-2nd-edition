package com.aneesh.graphql.product.web.input;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewInput(
        @NotBlank @Size(max = 60) String reviewer,
        @Min(1) @Max(5) int rating,
        @Size(max = 1000) String comment) {
}
