package com.aneesh.graphql.product.scalar;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;

/** DateTime as an ISO-8601 string, for example 2026-12-14T10:15:30Z. */
public final class DateTimeScalar {

    public static final GraphQLScalarType INSTANCE = GraphQLScalarType
            .newScalar()
            .name("DateTime")
            .description(
                    "An ISO-8601 date-time with offset, "
                            + "e.g. 2026-12-14T10:15:30Z")
            .coercing(new Coercing<OffsetDateTime, String>() {

                @Override
                public String serialize(Object value, GraphQLContext context,
                        Locale locale) {
                    if (value instanceof OffsetDateTime dateTime) {
                        return DateTimeFormatter.ISO_OFFSET_DATE_TIME
                                .format(dateTime);
                    }
                    throw new CoercingSerializeException(
                            "Expected an OffsetDateTime but got " + value);
                }

                @Override
                public OffsetDateTime parseValue(Object input,
                        GraphQLContext context, Locale locale) {
                    try {
                        return OffsetDateTime.parse(input.toString());
                    } catch (DateTimeParseException ex) {
                        throw new CoercingParseValueException(
                                "Not an ISO-8601 date-time: " + input);
                    }
                }

                @Override
                public OffsetDateTime parseLiteral(Value<?> input,
                        CoercedVariables variables,
                        GraphQLContext context, Locale locale) {
                    if (input instanceof StringValue string) {
                        return parseValue(string.getValue(), context, locale);
                    }
                    throw new CoercingParseLiteralException(
                            "DateTime must be a string");
                }
            })
            .build();

    private DateTimeScalar() {
    }
}
