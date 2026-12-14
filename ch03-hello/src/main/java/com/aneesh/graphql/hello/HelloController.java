package com.aneesh.graphql.hello;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class HelloController {

    @QueryMapping
    public String hello(@Argument String name) {
        return "Hello, " + (name == null ? "GraphQL" : name) + "!";
    }
}
