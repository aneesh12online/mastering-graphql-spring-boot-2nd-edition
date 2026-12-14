package com.aneesh.graphql.product.web;

import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.domain.Review;
import com.aneesh.graphql.product.service.ProductService;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ReviewFieldController {

    private final ProductService productService;

    public ReviewFieldController(ProductService productService) {
        this.productService = productService;
    }

    @SchemaMapping(typeName = "Review", field = "product")
    public Product product(Review review) {
        return productService.findById(review.getProductId());
    }
}
