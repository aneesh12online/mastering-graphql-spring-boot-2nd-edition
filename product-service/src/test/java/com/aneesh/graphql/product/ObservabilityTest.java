package com.aneesh.graphql.product;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spring for GraphQL records a timer for every request and every data
 * fetcher.
 */
@SpringBootTest
@AutoConfigureGraphQlTester
class ObservabilityTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Autowired
    MeterRegistry meterRegistry;

    @Test
    void recordsRequestAndDataFetcherMetrics() {
        graphQlTester.document("query { sellers { name } }").execute()
                .path("sellers").hasValue();

        assertThat(meterRegistry.find("graphql.request").timer()).isNotNull();
        assertThat(meterRegistry.find("graphql.datafetcher")
                .tag("graphql.field.name", "sellers").timer())
                .isNotNull();
    }
}
