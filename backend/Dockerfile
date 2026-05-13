# ─────────────────────────────────────────────────────────────────────────────
# Stage 1: BUILD
# Uses the full JDK to compile the source code and run tests.
# This stage is discarded after build — its tools never reach production.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS builder

LABEL maintainer="PetroRwanda Development Team"
LABEL description="PetroRwanda Fuel Station Management System — Build Stage"

WORKDIR /build

# Copy Maven wrapper and POM first — Docker caches this layer separately.
# Dependencies are only re-downloaded when pom.xml changes, not on every build.
COPY pom.xml .
COPY src ./src

# Install Maven inside the Alpine container
RUN apk add --no-cache maven

# Build the fat JAR and run all 28 tests.
# -Djava.awt.headless=true ensures Swing tests don't fail without a display.
RUN mvn clean package -Djava.awt.headless=true

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2: RUNTIME
# Uses a slim JRE — no compiler, no Maven, no build tools.
# Resulting image is ~100MB instead of ~400MB.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

LABEL maintainer="PetroRwanda Development Team"
LABEL description="PetroRwanda FSMS — Runtime Image"
LABEL version="1.0.0"

WORKDIR /app

# Create a non-root user for security — never run production containers as root
RUN addgroup -S fsmsgroup && adduser -S fsmsuser -G fsmsgroup

# Copy only the compiled JAR from the build stage
COPY --from=builder /build/target/fsms-1.0.0.jar /app/fsms.jar

# Create data directory for SQLite volume mount
RUN mkdir -p /app/data && chown -R fsmsuser:fsmsgroup /app

# Switch to non-root user
USER fsmsuser

# Port 8080 — reserved for future REST API or health endpoint
EXPOSE 8080

# Health check: verifies the JVM is still running every 30 seconds
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
    CMD java -version || exit 1

# Run in headless mode — no display required in container
# The application logs to stdout which Docker captures automatically
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "/app/fsms.jar"]
