package com.aneesh.graphql.product.inventory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stands in for a separate inventory REST service so that the sample runs on
 * its own.
 * In a real system this would live in another application.
 */
@RestController
public class InventoryController {

    @GetMapping("/api/inventory/{productId}")
    public StockLevel stock(@PathVariable Long productId) {
        return new StockLevel(productId, (int) (productId * 7 % 50));
    }
}
