FROM gradle:8.13-jdk17 AS builder
WORKDIR /build

COPY build.gradle settings.gradle ./
RUN gradle --no-daemon dependencies || true

COPY src ./src
RUN gradle --no-daemon clean bootJar -x test

FROM eclipse-temurin:17-jdk
WORKDIR /app

COPY --from=builder /build/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
