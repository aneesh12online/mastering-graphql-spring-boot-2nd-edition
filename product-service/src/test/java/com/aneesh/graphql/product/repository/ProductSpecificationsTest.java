package com.aneesh.graphql.product.repository;

import java.math.BigDecimal;

import com.aneesh.graphql.product.domain.Category;
import com.aneesh.graphql.product.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import static com.aneesh.graphql.product.repository.ProductSpecifications.inCategory;
import static com.aneesh.graphql.product.repository.ProductSpecifications.nameContains;
import static com.aneesh.graphql.product.repository.ProductSpecifications.priceBetween;
import static com.aneesh.graphql.product.repository.ProductSpecifications.ratingAtLeast;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository slice test against the Flyway-created H2 database and its sample
 * data.
 */
@DataJpaTest
class ProductSpecificationsTest {

    @Autowired
    ProductRepository products;

    @Test
    void combinesFilters() {
        var spec = Specification.allOf(
                nameContains("watch"), inCategory(Category.ELECTRONICS),
                priceBetween(new BigDecimal("100"), null),
                ratingAtLeast(3.5));

        assertThat(products.findAll(spec)).extracting(Product::getName)
                .containsExactly("Smart Watch");
    }

    @Test
    void nullFiltersAreIgnored() {
        var spec = Specification.allOf(nameContains(null), inCategory(null),
                priceBetween(null, null));

        assertThat(products.findAll(spec, Sort.by("id"))).hasSize(8);
    }
}
