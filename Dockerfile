# Этап 1: сборка приложения
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B package -DskipTests

# Этап 2: запуск приложения
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/classes ./classes

RUN mkdir -p /data

WORKDIR /data

<<<<<<< HEAD
ENTRYPOINT ["java", "-cp", "/app/classes", "org.example.Main"]
=======
ENTRYPOINT ["java", "-cp", "/app/classes", "org.example.Main"]
>>>>>>> 8daba78 (Add Docker build and publish workflow)
