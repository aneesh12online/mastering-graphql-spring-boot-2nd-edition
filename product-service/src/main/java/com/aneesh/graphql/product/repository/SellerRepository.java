package com.aneesh.graphql.product.repository;

import com.aneesh.graphql.product.domain.Seller;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerRepository extends JpaRepository<Seller, Long> {
}
