# syntax=docker/dockerfile:1
FROM gradle:8.14.3-jdk21 AS build
ARG MODULE
ARG TASK=bootJar
ENV GRADLE_USER_HOME=/cache/gradle
WORKDIR /src
COPY ${MODULE} ./${MODULE}
RUN --mount=type=cache,id=gradle8,target=/cache/gradle,sharing=locked \
    gradle -p ${MODULE} ${TASK} --no-daemon \
 && rm -f ${MODULE}/build/libs/*-plain.* \
 && cp ${MODULE}/build/libs/* /app.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
