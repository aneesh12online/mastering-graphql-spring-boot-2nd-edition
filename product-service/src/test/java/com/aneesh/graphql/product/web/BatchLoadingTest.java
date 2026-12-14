package com.aneesh.graphql.product.web;

import com.aneesh.graphql.product.inventory.InventoryClient;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves that @BatchMapping avoids the N+1 problem: 3 SQL queries for 8
 * products.
 */
@SpringBootTest(properties =
        "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureGraphQlTester
class BatchLoadingTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @MockitoBean
    InventoryClient inventory;

    @Test
    void loadsSellersAndReviewsInOneQueryEach() {
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class)
                .getStatistics();
        stats.clear();

        graphQlTester.document(
                """
                        query {
                          products { name seller { name } reviews { rating } }
                        }""")
                .execute()
                .path("products").entityList(Object.class).hasSize(8);

        // 1 query for products + 1 for all their sellers + 1 for all their
        // reviews
        assertThat(stats.getPrepareStatementCount()).isEqualTo(3);
    }
}
