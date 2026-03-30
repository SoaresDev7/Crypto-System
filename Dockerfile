
FROM maven:3-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/crypto-system-1.0-SNAPSHOT-jar-with-dependencies.jar app.jar
COPY .env .env

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]