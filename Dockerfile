# Use official OpenJDK image as base
FROM openjdk:21-jdk-slim

# Set working directory inside container
WORKDIR /app

# Copy Maven/Gradle build output JAR to container
COPY target/e-commerce-app-3.3.4.jar app.jar

# Expose the application port
EXPOSE 8080

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
