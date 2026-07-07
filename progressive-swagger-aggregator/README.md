# Progressive Swagger Aggregator

Сервис агрегирует OpenAPI-документацию зарегистрированных микросервисов и предоставляет единый Swagger UI.

## Задачи, выполняемые сервисов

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

## Конфигурация агрегатора

### Переменные окружения

- `DISCOVERY_SERVER_URL` — URL Eureka (например `http://localhost:8761`)
- `KEYCLOAK_URL` — базовый URL Keycloak
- `KEYCLOAK_REALM` — realm (по умолчанию `progressive-realm`)
- `KEYCLOAK_CLIENT_ID` — OAuth client-id (по умолчанию `progressive-client`)
- `REDIS_HOST` — Хост сервера Redis
- `REDIS_PORT` — Порт сервера Redis
- `REDIS_CACHE_TTL` — Время жизни данных в Redis

### Настройки `application.yaml` (Kubernetes / Local)
- [progressive.swagger-aggregator.cache](./src/main/java/com/github/ivanbakurevich/progressive/swagger/aggregator/config/properties/CacheProperties.java)
- [progressive.swagger-aggregator.source](./src/main/java/com/github/ivanbakurevich/progressive/swagger/aggregator/config/properties/SourceProperties.java)
- [progressive.swagger-aggregator.coordination](./src/main/java/com/github/ivanbakurevich/progressive/swagger/aggregator/config/properties/CoordinationProperties.java)
- [progressive.swagger-aggregator.oauth](./src/main/java/com/github/ivanbakurevich/progressive/swagger/aggregator/config/properties/OAuthProperties.java)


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

> **Специфика развертывания в Kubernetes:**  
> В кластере этот блок передается через Helm-values (под ключом `swaggerAggregatorService.config`) и автоматически монтируется как физический файл `application-k8s.yaml` в директорию `/app/config/`.
> Вы можете переопределять в `values.yaml` только необходимые параметры. Все неуказанные параметры примут безопасные дефолты из Java-кода.
>
> **Важно:** Поскольку Spring Boot читает конфигурацию строго при старте процесса, после изменения значений в `values.yaml` и деплоя чарта необходимо вручную инициировать перезапуск подов, чтобы они перечитали обновленный файл конфигурации с диска.

### Команда для безопасного перезапуска (Zero Downtime)

```bash
kubectl rollout restart deployment/swagger-aggregator-service-deployment -n <namespace>
```
*Или прожмите команду **Restart** в контекстном меню деплоймента в интерфейсе Lens.*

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
