
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .

RUN chmod +x mvnw && \
    ./mvnw --batch-mode --no-transfer-progress clean verify

FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

RUN mkdir -p /app/data

COPY --from=build /app/target/LinkShortener-1.0-SNAPSHOT.jar app.jar

VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "app.jar"]
