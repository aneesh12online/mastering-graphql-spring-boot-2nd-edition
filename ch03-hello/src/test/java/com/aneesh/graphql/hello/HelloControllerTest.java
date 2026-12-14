package com.aneesh.graphql.hello;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.graphql.test.tester.GraphQlTester;

@GraphQlTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    GraphQlTester graphQlTester;

    @Test
    void saysHelloToGraphQlByDefault() {
        graphQlTester.document("{ hello }")
                .execute()
                .path("hello").entity(String.class)
                .isEqualTo("Hello, GraphQL!");
    }

    @Test
    void saysHelloToTheGivenName() {
        graphQlTester.document("{ hello(name: \"Aneesh\") }")
                .execute()
                .path("hello").entity(String.class)
                .isEqualTo("Hello, Aneesh!");
    }
}
