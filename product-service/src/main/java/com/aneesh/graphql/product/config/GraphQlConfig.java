package com.aneesh.graphql.product.config;

import com.aneesh.graphql.product.scalar.DateTimeScalar;
import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.analysis.MaxQueryDepthInstrumentation;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQlConfig {

    /** Registers the custom DateTime scalar used by Review.createdAt. */
    @Bean
    RuntimeWiringConfigurer scalars() {
        return wiring -> wiring.scalar(DateTimeScalar.INSTANCE);
    }

    /**
     * Rejects queries nested deeper than 8 levels (product - reviews -
     * product - ...).
     */
    @Bean
    MaxQueryDepthInstrumentation maxQueryDepth() {
        return new MaxQueryDepthInstrumentation(8);
    }

    /** Rejects queries that ask for more than 200 fields in total. */
    @Bean
    MaxQueryComplexityInstrumentation maxQueryComplexity() {
        return new MaxQueryComplexityInstrumentation(200);
    }
}
