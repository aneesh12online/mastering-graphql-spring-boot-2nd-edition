package com.aneesh.graphql.product.error;

import java.util.List;
import java.util.Map;

import graphql.GraphQLError;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;

/** Turns exceptions from any controller into clear GraphQL errors. */
@ControllerAdvice
public class GraphQlErrorHandler {

    @GraphQlExceptionHandler
    public GraphQLError notFound(ProductNotFoundException ex,
            DataFetchingEnvironment env) {
        return GraphQLError.newError()
                .errorType(ErrorType.NOT_FOUND)
                .message(ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .extensions(Map.of("productId", ex.getProductId()))
                .build();
    }

    @GraphQlExceptionHandler
    public GraphQLError sellerNotFound(SellerNotFoundException ex,
            DataFetchingEnvironment env) {
        return GraphQLError.newError()
                .errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .build();
    }

    @GraphQlExceptionHandler
    public GraphQLError invalidInput(ConstraintViolationException ex,
            DataFetchingEnvironment env) {
        List<Map<String, String>> violations = ex.getConstraintViolations()
                .stream()
                .map(v -> Map.of("field",
                        lastNode(v.getPropertyPath().toString()), "message",
                        v.getMessage()))
                .toList();
        return GraphQLError.newError()
                .errorType(ErrorType.BAD_REQUEST)
                .message("Invalid input")
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .extensions(Map.of("violations", violations))
                .build();
    }

    @GraphQlExceptionHandler
    public GraphQLError badLogin(BadCredentialsException ex,
            DataFetchingEnvironment env) {
        return GraphQLError.newError()
                .errorType(ErrorType.UNAUTHORIZED)
                .message("Wrong user name or password")
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .build();
    }

    private static String lastNode(String propertyPath) {
        return propertyPath.substring(propertyPath.lastIndexOf('.') + 1);
    }
}
