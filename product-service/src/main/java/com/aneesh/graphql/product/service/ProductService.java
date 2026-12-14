package com.aneesh.graphql.product.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import com.aneesh.graphql.product.domain.Product;
import com.aneesh.graphql.product.domain.Review;
import com.aneesh.graphql.product.error.ProductNotFoundException;
import com.aneesh.graphql.product.error.SellerNotFoundException;
import com.aneesh.graphql.product.repository.ProductRepository;
import com.aneesh.graphql.product.repository.ReviewRepository;
import com.aneesh.graphql.product.repository.SellerRepository;
import com.aneesh.graphql.product.web.input.ProductFilter;
import com.aneesh.graphql.product.web.input.ProductInput;
import com.aneesh.graphql.product.web.input.ProductUpdateInput;
import com.aneesh.graphql.product.web.input.ReviewInput;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.aneesh.graphql.product.repository.ProductSpecifications.inCategory;
import static com.aneesh.graphql.product.repository.ProductSpecifications.nameContains;
import static com.aneesh.graphql.product.repository.ProductSpecifications.priceBetween;
import static com.aneesh.graphql.product.repository.ProductSpecifications.ratingAtLeast;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;

    private final SellerRepository sellers;

    private final ReviewRepository reviews;

    private final ReviewEvents reviewEvents;

    public ProductService(ProductRepository products,
            SellerRepository sellers,
            ReviewRepository reviews, ReviewEvents reviewEvents) {
        this.products = products;
        this.sellers = sellers;
        this.reviews = reviews;
        this.reviewEvents = reviewEvents;
    }

    public Product findById(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public List<Product> search(ProductFilter filter, Sort sort) {
        if (filter == null) {
            return products.findAll(sort);
        }
        Specification<Product> spec = Specification.allOf(
                nameContains(filter.nameContains()),
                inCategory(filter.category()),
                priceBetween(filter.minPrice(), filter.maxPrice()),
                ratingAtLeast(filter.minRating()));
        return products.findAll(spec, sort);
    }

    /**
     * One window (page) of products, ordered by id, for cursor pagination.
     */
    public Window<Product> page(ScrollPosition position, int size) {
        return products.findBy(Specification.unrestricted(),
                query -> query.sortBy(Sort.by("id")).limit(size)
                        .scroll(position));
    }

    @Transactional
    public Product create(ProductInput input) {
        if (!sellers.existsById(input.sellerId())) {
            throw new SellerNotFoundException(input.sellerId());
        }
        Product product = new Product(input.name(), input.description(),
                input.category(),
                input.price(), input.sellerId());
        return products.save(product);
    }

    @Transactional
    public Product update(Long id, ProductUpdateInput input) {
        Product product = findById(id);
        input.name().ifPresent(product::setName);
        if (!input.description().isOmitted()) {
            product.setDescription(input.description().value()); // null
                                                                 // clears it
        }
        input.category().ifPresent(product::setCategory);
        input.price().ifPresent(product::setPrice);
        return product; // changes are flushed when the transaction commits
    }

    @Transactional
    public boolean delete(Long id) {
        if (!products.existsById(id)) {
            return false;
        }
        reviews.deleteAll(reviews.findByProductIdOrderByCreatedAtDesc(id));
        products.deleteById(id);
        return true;
    }

    @Transactional
    public Review addReview(Long productId, ReviewInput input) {
        Product product = findById(productId);
        Review review = reviews
                .save(new Review(productId, input.reviewer(), input.rating(),
                        input.comment(), OffsetDateTime.now(ZoneOffset.UTC)));
        product.addRating(input.rating());
        reviewEvents.publish(review);
        return review;
    }
}
