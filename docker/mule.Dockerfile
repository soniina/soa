# syntax=docker/dockerfile:1
# Mule Maven Plugin 3.x требует Maven 3.8.
FROM maven:3.8.8-eclipse-temurin-11 AS build
WORKDIR /src
COPY mule-esb ./
COPY docker/mule/ /prebuilt/
ENV MAVEN_OPTS="-Djava.net.preferIPv4Stack=true"
RUN --mount=type=cache,id=m2,target=/root/.m2,sharing=locked \
    if [ -f /prebuilt/heroes-integration.jar ]; then \
      cp /prebuilt/heroes-integration.jar /heroes-integration.jar; \
    else \
      for i in 1 2 3; do \
        mvn -B -U -DskipTests -Daether.connector.http.retryHandler.count=5 package && break; \
        echo "Повтор сборки Mule ($i)"; sleep 10; \
      done \
      && cp target/*-mule-application.jar /heroes-integration.jar; \
    fi

FROM alpine:3.20 AS mule-dist
ARG MULE_VERSION=4.4.0
COPY docker/mule/ /dist/
RUN cd /dist && F=mule-standalone-${MULE_VERSION}.tar.gz \
 && P=org/mule/distributions/mule-standalone/${MULE_VERSION}/$F \
 && if [ ! -f "$F" ]; then \
      for i in 1 2 3 4 5; do \
        wget -q -O "$F" "https://repository.mulesoft.org/nexus/content/repositories/releases/$P" && break; \
        wget -q -O "$F" "https://repository.mulesoft.org/releases/$P" && break; \
        rm -f "$F"; echo "Повтор загрузки Mule ($i)"; sleep 5; \
      done; \
    fi \
 && tar -tzf "$F" > /dev/null \
 && mkdir -p /opt && tar -xzf "$F" -C /opt && mv /opt/mule-standalone-${MULE_VERSION} /opt/mule

FROM eclipse-temurin:11-jre
ENV MULE_HOME=/opt/mule
COPY --from=mule-dist /opt/mule /opt/mule
COPY --from=build /heroes-integration.jar /opt/mule/apps/
EXPOSE 29095
CMD ["/opt/mule/bin/mule", "console", "-M-Dsoap.host=heroes-service", "-M-Dgateway.host=api-gateway"]
