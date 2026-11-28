# SOA

REST-сервис, SOAP-сервис и Vue-клиент для лабораторной работы по сервис-ориентированной архитектуре.

- `human-being-service/` — сервис персонажей на Kotlin, Spring Boot и Gradle.
- `heroes-service/` — SOAP-сервис команд (Spring Boot + Apache CXF).
- `heroes-rest-adapter/` — REST-прослойка над SOAP-сервисом для клиента.
- `mule-esb/` — приложение Mule ESB, связывающее сервисы.
- `discovery-service/` — Eureka Server для регистрации экземпляров сервисов.
- `config-service/` — Spring Cloud Config Server с общими настройками сервисов.
- `api-gateway/` — Zuul Proxy с балансировкой Ribbon и поиском сервисов через Eureka.
- `frontend/` — общий клиент на Vue и Vite.

Спецификация API находится в [openapi.yaml](openapi.yaml), Swagger UI — в [index.html](index.html).

## Локальный запуск

```sh
docker compose up --build
```

На Windows используйте Docker Desktop в режиме Linux-контейнеров.
Фронтенд доступен по адресу `https://localhost:28443`.
