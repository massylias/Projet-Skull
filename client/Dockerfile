# ===== Étape 1 : Build =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# ===== Étape 2 : Runtime =====
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S skull && adduser -S skull -G skull
COPY --from=build /app/target/*.war app.war
USER skull
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.war"]