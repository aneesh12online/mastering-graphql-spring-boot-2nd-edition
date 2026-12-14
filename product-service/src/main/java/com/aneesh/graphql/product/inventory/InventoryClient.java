package com.aneesh.graphql.product.inventory;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/** A declarative HTTP client for the inventory REST service. */
@HttpExchange("/api/inventory")
public interface InventoryClient {

    @GetExchange("/{productId}")
    StockLevel stockFor(@PathVariable Long productId);
}
