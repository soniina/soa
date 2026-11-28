# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /src
COPY ${MODULE}/pom.xml ./pom.xml
COPY ${MODULE}/src ./src
RUN --mount=type=cache,id=m2,target=/root/.m2,sharing=locked \
    mvn -B -DskipTests package && cp target/${MODULE}.jar /app.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
