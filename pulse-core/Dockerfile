# Multi-stage build for pulse-core

# Stage 1: Build
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
COPY ../pulse-common/pom.xml ../pulse-common/
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
COPY ../pulse-common/src ../pulse-common/src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM openjdk:17-jdk-slim
WORKDIR /app

# Create non-root user
RUN groupadd -r pulsewatch && useradd -r -g pulsewatch pulsewatch

# Copy JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Change ownership
RUN chown -R pulsewatch:pulsewatch /app

# Switch to non-root user
USER pulsewatch

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM options
ENV JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
