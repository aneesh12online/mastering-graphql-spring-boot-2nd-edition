package com.aneesh.graphql.product.web;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.domain.Review;
import com.aneesh.graphql.product.domain.Seller;
import com.aneesh.graphql.product.inventory.InventoryClient;
import com.aneesh.graphql.product.repository.ReviewRepository;
import com.aneesh.graphql.product.repository.SellerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClientException;

/**
 * Resolves the fields of Product that are not simple properties of the
 * entity.
 */
@Controller
public class ProductFieldController {

    private static final Logger log = LoggerFactory
            .getLogger(ProductFieldController.class);

    private final SellerRepository sellers;

    private final ReviewRepository reviews;

    private final InventoryClient inventory;

    public ProductFieldController(SellerRepository sellers,
            ReviewRepository reviews, InventoryClient inventory) {
        this.sellers = sellers;
        this.reviews = reviews;
        this.inventory = inventory;
    }

    /**
     * One SQL query for the sellers of all products in the response, not one
     * per product.
     */
    @BatchMapping
    public Map<Product, Seller> seller(List<Product> products) {
        List<Long> ids = products.stream().map(Product::getSellerId)
                .distinct().toList();
        Map<Long, Seller> byId = sellers.findAllById(ids).stream()
                .collect(
                        Collectors.toMap(Seller::getId, Function.identity()));
        return products.stream()
                .collect(Collectors.toMap(Function.identity(),
                        p -> byId.get(p.getSellerId())));
    }

    /** One SQL query for the reviews of all products in the response. */
    @BatchMapping
    public Map<Product, List<Review>> reviews(List<Product> products) {
        List<Long> ids = products.stream().map(Product::getId).toList();
        Map<Long, List<Review>> byProduct = reviews
                .findByProductIdInOrderByCreatedAtDesc(ids).stream()
                .collect(Collectors.groupingBy(Review::getProductId));
        return products.stream()
                .collect(Collectors.toMap(Function.identity(),
                        p -> byProduct.getOrDefault(p.getId(), List.of())));
    }

    /**
     * Stock comes from another service over REST. If it fails, the field is
     * null and the rest still works.
     */
    @SchemaMapping
    public Integer stock(Product product) {
        try {
            return inventory.stockFor(product.getId()).available();
        } catch (RestClientException ex) {
            log.warn("Inventory service unavailable for product {}: {}",
                    product.getId(), ex.getMessage());
            return null;
        }
    }
}
