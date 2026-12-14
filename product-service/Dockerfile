# Build the jar first:  ./mvnw -pl product-service -am package
# Then:                 docker build -t product-service product-service
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/product-service-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8080
USER 1000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
