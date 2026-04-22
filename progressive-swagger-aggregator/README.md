# Progressive Swagger Aggregator

Сервис агрегирует OpenAPI-документацию зарегистрированных микросервисов и предоставляет единый Swagger UI.

## Что делает сервис

- находит сервисы через Eureka;
- фильтрует сервисы по metadata-флагу `expose-public-swagger=true`;
- загружает OpenAPI JSON по service-id (через Spring Cloud LoadBalancer);
- кэширует исходный OpenAPI JSON в Redis;
- при отдаче документации применяет кастомайзеры (OAuth схема, метаданные LIVE/OFFLINE, время синхронизации).

## Основные URL

- Swagger UI агрегатора: `/docs`
- OpenAPI агрегатора (технический): `/docs/api/documentation`
- Проксирование документации сервиса: `/docs/proxy/docs/{serviceId}`

Пример:

- `/docs/proxy/docs/progressive-core`

## Как подключить новый сервис в агрегатор

Чтобы сервис отображался в `/docs`, он должен удовлетворять требованиям ниже.

### 1) Зарегистрироваться в Eureka

Сервис должен быть виден Discovery клиенту агрегатора (иметь корректный `spring.application.name` и регистрацию в Eureka).

### 2) Включить metadata-флаг

В сервисе должен быть установлен metadata-флаг:

```yaml
eureka:
  instance:
    metadata-map:
      expose-public-swagger: true
```

Без этого флага сервис не попадет в список агрегируемых.

### 3) Экспонировать OpenAPI по ожидаемому пути

По умолчанию агрегатор запрашивает OpenAPI у каждого сервиса по пути:

- `/api/documentation`

Это задается в `progressive.swagger-aggregator.source.open-api-base-path`.

Рекомендуемая настройка подключаемого сервиса:

```yaml
springdoc:
  api-docs:
    path: /api/documentation
```

### 4) Опционально: поддерживать ETag (рекомендуется)

Если сервис отдает `ETag`, агрегатор отправляет `If-None-Match` и может получить `304 Not Modified` вместо полного JSON.
Это снижает сетевую нагрузку и ускоряет синхронизацию.

Если ETag не поддерживается, агрегатор продолжит работать, но будет чаще перезагружать полную спецификацию.

## Конфигурация агрегатора

### Базовые переменные окружения

- `DISCOVERY_SERVER_URL` — URL Eureka (например `http://localhost:8761`)
- `KEYCLOAK_URL` — базовый URL Keycloak
- `KEYCLOAK_REALM` — realm (по умолчанию `progressive-realm`)
- `KEYCLOAK_CLIENT_ID` — OAuth client-id (по умолчанию `progressive-client`)
- `REDIS_HOST` — Хост сервера Redis
- `REDIS_PORT` — Порт сервера Redis
- `REDIS_CACHE_TTL` — Время жизни данных в Redis

### Настройки `application.yaml`

```yaml
progressive:
  swagger-aggregator:
    cache:
      ttl: 24h
    source:
      protocol: http
      open-api-base-path: /api/documentation
    coordination:
      sync-interval-seconds: 3600
      fetch-openapi-on-startup: true
      fetch-openapi-on-refresh: true
    oauth:
      authorization-url: ${KEYCLOAK_URL}/realms/${KEYCLOAK_REALM:progressive-realm}/protocol/openid-connect/auth
      token-url: ${KEYCLOAK_URL}/realms/${KEYCLOAK_REALM:progressive-realm}/protocol/openid-connect/token
      scopes:
        openid: Standard OpenID Scope
```

Где:

- `source.*` — откуда агрегатор читает OpenAPI у сервисов;
- `coordination.*` — периодическая синхронизация и prefetch;
- `oauth.*` — OAuth2 схема, которая внедряется в OpenAPI при выдаче.

## Локальный запуск

Запуск модуля:

```bash
./gradlew :progressive-swagger-aggregator:bootRun --args='--spring.profiles.active=local'
```

По умолчанию профиль `local` использует:

- Eureka: `http://localhost:8761`
- порт сервиса: `8082`
- Redis `http://localhost:6379`

### Переменные окружения (Docker Compose)

Вы можете настроить сервис через `.env` файл. Если переменные не заданы, используются значения по умолчанию из профиля `docker`.


| Переменная                           | Описание            | Значение по умолчанию       |
|:-------------------------------------|:--------------------|:----------------------------|
| `REDIS_SWAGGER_AGGREGATOR_HOST`      | Хост Redis          | `swagger-aggregator-redis`  |
| `REDIS_SWAGGER_AGGREGATOR_PORT`      | Порт Redis          | `6379`                      |
| `REDIS_SWAGGER_AGGREGATOR_CACHE_TTL` | TTL кэша (duration) | `24h` (из application.yaml) |
