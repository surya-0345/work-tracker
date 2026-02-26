# Build stage
FROM eclipse-temurin:24-jdk AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Make mvnw executable and build the application
RUN chmod +x ./mvnw
# Skip tests to speed up the build during deployment
RUN ./mvnw clean package -DskipTests

# Run stage
FROM eclipse-temurin:24-jre
WORKDIR /app
# Copy the built jar file from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the port your app runs on
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
