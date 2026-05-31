# Progressive

## Переменные окружения

| Переменная                | Пример значения                              | Описание                                           |
|---------------------------|----------------------------------------------|----------------------------------------------------|
| POSTGRES_URL              | jdbc:postgresql://localhost:5432/progressive | URL для подключения к PostgreSQL                   |
| POSTGRES_USERNAME         | postgres                                     | Имя пользователя для подключения к PostgreSQL      |
| POSTGRES_PASSWORD         | postgres                                     | Пароль для подключения к PostgreSQL                |
| HIBERNATE_CONNECTION_POOL | 10                                           | Максимальное количество соединений в пуле HikariCP |

[//]: # (TODO внести настроки приложение в таблицу окружений)
## Проверка состояния приложения

Эндпоинты для liveness/readiness проб (Kubernetes, оркестраторы):

| Проба     | Путь                       | Описание                                                                |
|-----------|----------------------------|-------------------------------------------------------------------------|
| Liveness  | /actuator/health/liveness  | Приложение живо; при ошибке оркестратор может перезапустить контейнер.  |
| Readiness | /actuator/health/readiness | Готовность принимать трафик; при ошибке трафик не направляется. |

Базовый health: `/actuator/health`.

## Подготовка (Environment)

Перед запуском создайте файл `.env` на основе примера и заполните необходимые переменные:

```bash
cp .env.example .env
```

## Запуск проекта локально (Development)

Запуск инфраструктуры и всех сервисов:
```bash
docker-compose -f compose.yaml -f compose.local.yaml up -d --build
```

Запуск только инфраструктуры (базы данных и keycloak):
```bash
docker-compose -f compose.yaml -f compose.local.yaml up -d db-auth db-core keycloak discovery-server swagger-aggregator-redis prometheus grafana redis-insight
```

## Запуск проекта локально (Prod)

Запуск инфраструктуры и всех сервисов (эмуляция prod, доступ через gateway):
```bash
docker-compose -f compose.yaml -f compose.prod.yaml up -d --build
```
