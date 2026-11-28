# syntax=docker/dockerfile:1
# Zuul-шлюз: Spring Boot 2.3 и Gradle 6, нужна Java 11.
FROM gradle:6.9.4-jdk11 AS build
ENV GRADLE_USER_HOME=/cache/gradle
WORKDIR /src
COPY api-gateway ./api-gateway
RUN --mount=type=cache,id=gradle6,target=/cache/gradle,sharing=locked \
    gradle -p api-gateway bootJar --no-daemon \
 && cp api-gateway/build/libs/*.jar /app.jar

FROM eclipse-temurin:11-jre-alpine
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
