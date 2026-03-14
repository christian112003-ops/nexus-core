# ─── Build Stage ──────────────────────────────────────────────────────────────
# Official Maven image with JDK 21 — no local Maven or wrapper JAR needed
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Copy POM first — Docker layer cache: only re-downloads deps if pom.xml changes
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source and build the fat JAR
COPY src src
RUN mvn package -DskipTests -q

# ─── Runtime Stage ────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL maintainer="nexus-core"
LABEL description="Nexus-Core Dynamic Rules Engine"
LABEL java.version="21"
LABEL architecture="hexagonal"

# Security: run as non-root
RUN addgroup -S nexus && adduser -S nexus -G nexus
USER nexus

WORKDIR /app

# Copy JAR from build stage
COPY --from=builder /build/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Start with ZGC (best GC for low-latency with Virtual Threads)
ENTRYPOINT ["java", \
    "-XX:+UseZGC", \
    "-XX:+ZGenerational", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
