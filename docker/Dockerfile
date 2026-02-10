# ============================================
# Java Spark Wrapper - Dockerfile
# ============================================
FROM eclipse-temurin:21-jdk-jammy AS builder

WORKDIR /app

# Copy Maven files first (for dependency caching)
COPY pom.xml .
COPY src ./src

# Build application
RUN apt-get update && apt-get install -y maven && \
    mvn clean package -DskipTests -Pproduction && \
    apt-get remove -y maven && apt-get autoremove -y && \
    rm -rf /root/.m2

# ============================================
# Runtime stage
# ============================================
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Install useful tools
RUN apt-get update && \
    apt-get install -y --no-install-recommends curl procps && \
    rm -rf /var/lib/apt/lists/*

# Create directories
RUN mkdir -p uploads exports temp logs spark-warehouse

# Copy JAR from builder
COPY --from=builder /app/target/java-spark-wrapper-1.0.0-SNAPSHOT.jar app.jar

# Environment defaults
ENV APP_PORT=8086
ENV JAVA_OPTS="-Xmx4g -Xms1g"
ENV SPARK_DRIVER_MEMORY=2g

EXPOSE 8086

# Health check
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
    CMD curl -f http://localhost:8086/api/spark/status || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=$APP_PORT -jar app.jar"]
