# Mastering GraphQL with Spring Boot, Second Edition: companion code

Code for the book *Mastering GraphQL with Spring Boot, Second Edition* by Aneesh Kumar.
Every module builds and its tests pass with Spring Boot 4.2.0, Spring for GraphQL 2.1.0 and JDK 21.

## Prerequisites

- JDK 17 or newer (tested with JDK 21)
- Nothing else: the Maven wrapper (`mvnw`) downloads Maven for you
- Optional: Docker, only for the PostgreSQL profile and the container image (not tested by the author)

## Build and test everything

```bash
./mvnw verify            # Windows: mvnw.cmd verify
```

## Modules

| Module | Chapters | What it shows |
|---|---|---|
| `ch03-hello` | 3 | The smallest Spring for GraphQL app: one query and a test |
| `product-service` | 4-16, 18 | The Product Service that grows through the book: schema, JPA, controllers, mutations, validation, filtering, cursor pagination, errors, tests, security (HTTP Basic and JWT), subscriptions (WebSocket and SSE), `@BatchMapping`, observability, Dockerfile |
| `product-client` | 17 | Calling the service with `HttpSyncGraphQlClient` |

## Run the Product Service

```bash
./mvnw -pl product-service spring-boot:run
```

- GraphiQL: http://localhost:8080/graphiql
- GraphQL endpoint: `POST http://localhost:8080/graphql`
- WebSocket subscriptions: `ws://localhost:8080/graphql-ws`
- Demo users: `user` / `password` (role USER) and `admin` / `admin123` (roles USER, ADMIN)

Try a query:

```bash
curl -s localhost:8080/graphql -H "Content-Type: application/json" \
  -d '{"query":"{ products { name price seller { name } } }"}'
```

Then, with the service running, run the client:

```bash
./mvnw -pl product-client spring-boot:run
```

## PostgreSQL (optional, not tested by the author)

```bash
docker compose -f product-service/compose.yaml up -d
./mvnw -pl product-service spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Security note

The demo users and the JWT signing key in `application.properties` are for learning only.
Set `APP_JWT_SECRET` (see `.env.example`) and use a real user store in any real deployment.

## License

MIT, see [LICENSE](LICENSE).
