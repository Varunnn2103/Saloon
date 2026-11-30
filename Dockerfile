# ─── Multi-Stage Spring Boot Backend Dockerfile ─────────────────────────────
# Stage 1: Build JAR using Maven
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

RUN chmod +x mvnw && ./mvnw dependency:go-offline -B || true

COPY src src

RUN ./mvnw clean package -DskipTests -B

# Stage 2: Runtime image
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app

RUN addgroup -S saloon && adduser -S saloon -G saloon \
    && mkdir -p /app/uploads \
    && chown -R saloon:saloon /app

COPY --from=builder --chown=saloon:saloon /build/target/saloon-booking-platform-1.0.0-SNAPSHOT.jar app.jar

USER saloon

EXPOSE 8080

ENV SERVER_PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
