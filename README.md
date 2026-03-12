# Progressive

## Переменные окружения

| Переменная                | Пример значения                              | Описание                                           |
|---------------------------|----------------------------------------------|----------------------------------------------------|
| POSTGRES_URL              | jdbc:postgresql://localhost:5432/progressive | URL для подключения к PostgreSQL                   |
| POSTGRES_USERNAME         | postgres                                     | Имя пользователя для подключения к PostgreSQL      |
| POSTGRES_PASSWORD         | postgres                                     | Пароль для подключения к PostgreSQL                |
| HIBERNATE_CONNECTION_POOL | 10                                           | Максимальное количество соединений в пуле HikariCP |

## Проверка состояния приложения (TODO)

| Проба     | Путь                       |
|-----------|----------------------------|
| Liveness  | /actuator/health/liveness  |
| Readiness | /actuator/health/readiness |
