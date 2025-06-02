FROM eclipse-temurin:17-jdk-alpine AS builder
COPY . .

# Resolve dependencies and download Gradle plugins
RUN chmod +x gradlew && ./gradlew dependencies --stacktrace

RUN ./gradlew build -x test


FROM eclipse-temurin:17-jre-alpine

COPY --from=builder /build/libs/eVALeBike-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

