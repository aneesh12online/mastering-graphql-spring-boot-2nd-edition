package com.aneesh.graphql.product.web;

import java.util.List;

import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.domain.Seller;
import com.aneesh.graphql.product.repository.ProductRepository;
import com.aneesh.graphql.product.repository.SellerRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

@Controller
public class SellerController {

    private final SellerRepository sellers;

    private final ProductRepository products;

    public SellerController(SellerRepository sellers,
            ProductRepository products) {
        this.sellers = sellers;
        this.products = products;
    }

    @QueryMapping
    public List<Seller> sellers() {
        return sellers.findAll();
    }

    @QueryMapping
    public Seller seller(@Argument Long id) {
        return sellers.findById(id).orElse(null);
    }

    @SchemaMapping(typeName = "Seller", field = "products")
    public List<Product> products(Seller seller) {
        return products.findBySellerIdOrderByName(seller.getId());
    }

    /** Field-level security: only admins see a seller's email address. */
    @SchemaMapping(typeName = "Seller", field = "email")
    @PreAuthorize("hasRole('ADMIN')")
    public String email(Seller seller) {
        return seller.getEmail();
    }
}
