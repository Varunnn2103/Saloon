# ─── Spring Boot Backend Dockerfile ─────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runner
WORKDIR /app

# Add non-root user and pre-create uploads directory with proper ownership
RUN addgroup -S saloon && adduser -S saloon -G saloon \
    && mkdir -p /app/uploads \
    && chown -R saloon:saloon /app

# Copy built JAR from target directory
COPY --chown=saloon:saloon target/saloon-booking-platform-1.0.0-SNAPSHOT.jar app.jar

USER saloon

EXPOSE 8080

ENV SERVER_PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
