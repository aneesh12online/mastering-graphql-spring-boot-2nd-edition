package com.aneesh.graphql.product.repository;

import java.util.Collection;
import java.util.List;

import com.aneesh.graphql.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository
        extends
            JpaRepository<Product, Long>,
            JpaSpecificationExecutor<Product> {

    List<Product> findBySellerIdOrderByName(Long sellerId);

    List<Product> findBySellerIdIn(Collection<Long> sellerIds);
}
