# Multi-stage build for Notification Service
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-25-alpine AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

RUN addgroup -S notification && adduser -S notification -G notification

COPY --from=builder /app/target/*.jar app.jar

USER notification

EXPOSE 3020

ENV JAVA_TOOL_OPTIONS="-XX:+EnableVirtualThreads"

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
