package com.aneesh.graphql.product.web;

import java.util.List;

import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.domain.Review;
import com.aneesh.graphql.product.error.ProductNotFoundException;
import com.aneesh.graphql.product.service.ProductService;
import com.aneesh.graphql.product.web.input.ProductFilter;
import com.aneesh.graphql.product.web.input.ProductInput;
import com.aneesh.graphql.product.web.input.ProductSort;
import com.aneesh.graphql.product.web.input.ProductUpdateInput;
import com.aneesh.graphql.product.web.input.ReviewInput;
import jakarta.validation.Valid;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

@Controller
public class ProductController {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @QueryMapping
    public Product product(@Argument Long id) {
        try {
            return productService.findById(id);
        } catch (ProductNotFoundException ex) {
            return null; // the schema says product(id) is nullable: null
                         // means "not found"
        }
    }

    @QueryMapping
    public List<Product> products(@Argument ProductFilter filter,
            @Argument ProductSort sort) {
        return productService.search(filter, sort.toSort());
    }

    @QueryMapping
    public Window<Product> productPage(ScrollSubrange subrange) {
        ScrollPosition position = subrange.position()
                .orElse(ScrollPosition.keyset());
        int size = subrange.count().orElse(DEFAULT_PAGE_SIZE);
        return productService.page(position, size);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Product addProduct(@Argument @Valid ProductInput input) {
        return productService.create(input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Product updateProduct(@Argument Long id,
            @Argument ProductUpdateInput input) {
        return productService.update(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public boolean deleteProduct(@Argument Long id) {
        return productService.delete(id);
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public Review addReview(@Argument Long productId,
            @Argument @Valid ReviewInput input) {
        return productService.addReview(productId, input);
    }
}
