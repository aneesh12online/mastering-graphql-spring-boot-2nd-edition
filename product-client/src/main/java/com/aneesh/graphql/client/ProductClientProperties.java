package com.aneesh.graphql.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("product-service")
public record ProductClientProperties(String url) {
}
