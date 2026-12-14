package com.aneesh.graphql.client;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@EnableConfigurationProperties(ProductClientProperties.class)
public class ClientConfig {

    /**
     * Prints the electronics catalogue once at start-up (not during tests).
     */
    @Bean
    @Profile("!test")
    ApplicationRunner printCatalog(ProductCatalogClient client) {
        return args -> client.productsIn("ELECTRONICS")
                .forEach(p -> System.out.printf("%-22s %8.2f  rating %.1f%n",
                        p.name(), p.price(), p.totalRating()));
    }
}
