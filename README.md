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
docker-compose -f compose.yaml -f compose.local.yaml up -d db-auth db-core keycloak discovery-server swagger-aggregator-redis redis-insight
```

## Запуск проекта локально (Prod)

Запуск инфраструктуры и всех сервисов (эмуляция prod, доступ через gateway):
```bash
docker-compose -f compose.yaml -f compose.prod.yaml up -d --build
```



## 🛠️ Локальная разработка и оркестрация (Kubernetes & Helm)

Вся инфраструктура проекта упакована в единый Helm-чарт, расположенный в папке `k8s/`. Конфигурация DEV-стенда полностью управляется через файл `k8s/values.yaml`.

### 📦 Полноценный деплой экосистемы

Для развертывания или обновления всей пачки микросервисов и баз данных используется единая команда (секретные токены передаются "в воздухе"):
```bash
helm upgrade --install progressive ./k8s \
  --set registry.secrets.token="..." \
  --set coreService.secrets.vaultToken="..." \
  --set corePostgres.secrets.password="..." \
  --set keycloakPostgres.secrets.password="..." \
  --set keycloak.secrets.clientSecret="..." \
  --set vault.secrets.unsealKey="..."
```

### 🔬 Полезные команды Helm (Отладка и Проверка)

**1. Тестирование генерации без деплоя (Dry Run):**
Если вы внесли изменения в YAML-манифесты или `values.yaml` и хотите проверить, что структура валидна, но не хотите ничего менять в реальном кластере:
```bash
# Проверка на стороне вашего компьютера (быстро)
helm template progressive ./k8s --values k8s/values.yaml

# Проверка с симуляцией на стороне сервера Kubernetes (надежно)
helm upgrade --install progressive ./k8s --dry-run=client
```

**2. Как обновить только часть сервисов или один модуль:**
В Kubernetes работает механизм `Three-way Merge Patch`. Если вы изменили конфигурацию только одного сервиса (например, поменяли тег или порт у `core-service`), вам **не нужно** тушить систему. Вы просто запускаете стандартную команду:
```bash
helm upgrade --install progressive ./k8s ...
```
*Kubernetes сравнит новый манифест со старым, увидит изменения ТОЛЬКО в `core-service`, плавно перезапустит только его под (Rolling Update), а базы данных, Редис, Шлюз и Еврику вообще не тронет, сохранив их аптайм!*

---

### 🔌 Управление портами баз данных и сервисов (Скрипт туннелей)

Поскольку сеть Kubernetes изолирована, ваш Mac не видит порты баз напрямую. Для открытия выборочных дверей используется скрипт `scripts/tunnel.sh`, который автоматически берет кастомные внешние порты из вашего файла `.env` в корне проекта.

**Использование:**
```bash
# 1. Выборочный запуск (Рекомендуется! Откроет ТОЛЬКО две базы в DataGrip)
./scripts/tunnel.sh start core-postgres keycloak-postgres

# 2. Запустить туннели вообще для всех 10 компонентов системы:
./scripts/tunnel.sh start

# 3. Посмотреть список портов, которые сейчас заняты туннелями Кубера:
./scripts/tunnel.sh status

# 4. Выборочно закрыть туннель к одной базе:
./scripts/tunnel.sh stop core-postgres

# 5. Полное закрытие всех фоновых туннелей (освобождает порты Мака):
./scripts/tunnel.sh stop
```
ℹ️ *Туннели привязываются к объекту `Service` (сетевой вывеске), поэтому вы можете сколько угодно перекомпилировать Java-код и делать `helm upgrade` — открытые порты в DataGrip/Postman не разорвутся.*





## 🛠️ Локальная разработка и отладка (Kubernetes)

Для комфортной работы с инфраструктурой кластера из локальных утилит (IntelliJ IDEA, DataGrip, Postman) используется автоматический скрипт управления туннелями.

### 📋 Требования
Скрипт автоматически парсит конфигурационный файл `.env` в корне проекта и вытаскивает оттуда внешние порты (переменные `DB_CORE_EXT_PORT`, `CORE_EXT_PORT` и т.д.). Убедитесь, что файл `.env` присутствует в корне.

### 🚀 Использование скрипта
Перед первым запуском выдайте скрипту права на исполнение (выполняется один раз):
```bash
chmod +x scripts/tunnel.sh
```

**1. Выборочный запуск (Рекомендуется для экономии портов):**
Если вам для тестов кода из IDEA нужны только базы данных PostgreSQL (основная ядра и авторизации):
```bash
./scripts/tunnel.sh start core-postgres keycloak-postgres
```

**2. Запуск вообще всех туннелей кластера:**
```bash
./scripts/tunnel.sh start
```

**3. Проверить, какие порты сейчас заняты туннелями:**
```bash
./scripts/tunnel.sh status
```

**4. Выборочное закрытие туннелей:**
```bash
./scripts/tunnel.sh stop core-postgres
```

**5. Полная очистка портов Мака (гасит все фоновые туннели К8s):**
```bash
./scripts/tunnel.sh stop
```

ℹ️ *Скрипт работает независимо от перезапусков подов. Вы можете обновлять Java-код через Helm, туннели к сервисам не разорвутся.*

## Управление локальным кластером (Kind)

Для минимизации нагрузки на CPU и RAM в периоды простоя кластер можно останавливать. Благодаря настроенным PersistentVolumeClaims (PVC) состояние баз данных (PostgreSQL, Redis) и HashiCorp Vault полностью сохраняется.

### Остановка кластера

1. Завершить работу всех фоновых туннелей port-forward:
```bash
./scripts/tunnel.sh stop
```

2. Остановить управляющий контейнер кластера Kind:
```bash
docker stop progressive-cluster-control-plane
```

### Запуск кластера

1. Запустить контейнер кластера:
```bash
docker start progressive-cluster-control-plane
```

2. Инициализировать проброс портов инфраструктурных сервисов (используя переменные портов из `.env`):
```bash
./scripts/tunnel.sh start vault core-postgres keycloak-postgres
```

3. В случае возникновения race condition (если Spring-сервисы инициализировались до завершения unseal в Vault и упали по таймауту), выполнить принудительный рестарт деплоймента приложения:
```bash
kubectl rollout restart deployment core-service-deployment
```
