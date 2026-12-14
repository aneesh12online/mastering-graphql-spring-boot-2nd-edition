package com.aneesh.graphql.product.web.input;

import java.math.BigDecimal;

import com.aneesh.graphql.product.domain.Category;
import org.springframework.graphql.data.ArgumentValue;

/**
 * A partial update. ArgumentValue tells three cases apart: the field was left
 * out,
 * it was set to null, or it was set to a value.
 */
public record ProductUpdateInput(
        ArgumentValue<String> name,
        ArgumentValue<String> description,
        ArgumentValue<Category> category,
        ArgumentValue<BigDecimal> price) {
}
