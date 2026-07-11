# ---------- Build stage: compile the jar ----------
# Uses a Maven image so we don't depend on the wrapper downloading Maven inside the build.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache dependencies first (this layer is reused unless pom.xml changes).
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Now build the app.
COPY src ./src
RUN mvn -B -DskipTests package

# ---------- Run stage: small runtime image ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
# Use the MySQL profile inside Docker (values come from docker-compose env).
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "app.jar"]
