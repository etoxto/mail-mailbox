FROM gradle:8.8-jdk21 AS builder
WORKDIR /workspace

COPY gradlew .
COPY gradle ./gradle
COPY settings.gradle .
COPY build.gradle.kts .
COPY src ./src

RUN chmod +x gradlew && ./gradlew --no-daemon clean bootJar

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /workspace/build/libs/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
