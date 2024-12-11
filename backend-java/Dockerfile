# syntax=docker/dockerfile:1

################################################################################
# Stage 1: Dependency Resolution
################################################################################
FROM eclipse-temurin:21-jdk-jammy AS deps

WORKDIR /build

# Copy Maven Wrapper and configuration
COPY --chmod=0755 mvnw mvnw
COPY .mvn/ .mvn/
COPY pom.xml pom.xml

# Download dependencies
RUN --mount=type=cache,target=/root/.m2 ./mvnw dependency:go-offline -DskipTests

################################################################################
# Stage 2: Build the Application
################################################################################
FROM deps AS build

WORKDIR /build

# Copy source code
COPY ./src ./src

# Package the application
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw clean package -DskipTests

################################################################################
# Stage 3: Create the Final Runtime Image
################################################################################
FROM eclipse-temurin:21-jre-jammy AS runtime

# Create a non-privileged user for running the application
ARG UID=10001
RUN adduser \
    --disabled-password \
    --gecos "" \
    --home "/nonexistent" \
    --shell "/sbin/nologin" \
    --no-create-home \
    --uid "${UID}" \
    appuser
USER appuser

WORKDIR /app

# Copy the Spring Boot JAR from the build stage
COPY --from=build /build/target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
