# Stage 1: Build the application
FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
# Download dependencies first to cache them
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Expose the configured port (8686 as per application.properties)
EXPOSE 8686

# Use the configured port for the application if not already set by properties
ENTRYPOINT ["java", "-jar", "app.jar", "--server.port=8686"]
