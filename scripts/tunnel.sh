#!/usr/bin/env zsh

ENV_FILE="./.env"
PID_DIR="/tmp/k8s_tunnels"
mkdir -p "$PID_DIR"

# 1. Функция автоматического чтения портов из .env
get_port() {
  local var_name=$1
  local default_port=$2
  if [ -f "$ENV_FILE" ]; then
    local val=$(grep -E "^${var_name}=" "$ENV_FILE" | cut -d'=' -f2)
    if [ ! -z "$val" ]; then
      echo "$val"
      return
    fi
  fi
  echo "$default_port"
}

# 2. Список сервисов (совместимый с zsh/bash массив строк)
SERVICES_DATA=(
  "core-postgres:core-postgres:DB_CORE_EXT_PORT:5432"
  "keycloak-postgres:keycloak-postgres:DB_AUTH_EXT_PORT:5432"
  "core-service:core-service:CORE_EXT_PORT:8080"
  "core-redis:core-redis:CORE_REDIS_EXT_PORT:6379"
  "gateway-service:gateway-service:GATEWAY_EXT_PORT:8080"
  "keycloak:keycloak:KEYCLOAK_EXT_PORT:8080"
  "swagger-service:swagger-aggregator-service:SWAGGER_AGGREGATOR_EXT_PORT:8080"
  "swagger-redis:swagger-aggregator-redis:SWAGGER_AGGREGATOR_REDIS_EXT_PORT:6379"
  "discovery-service:discovery-service:DISCOVERY_EXT_PORT:8761"
  "vault:vault:VAULT_EXT_PORT:8200"
)

find_service_data() {
  local search_key=$1
  for item in "${SERVICES_DATA[@]}"; do
    local key=$(echo "$item" | cut -d':' -f1)
    if [ "$key" = "$search_key" ]; then
      echo "$item"
      return
    fi
  done
  echo ""
}

start_tunnel() {
  local key=$1
  local data=$(find_service_data "$key")

  if [ -z "$data" ]; then
    echo "❌ Ошибка: Сервис '$key' не найден в справочнике скрипта!"
    return
  fi

  # Распаковываем параметры
  local svc_name=$(echo "$data" | cut -d':' -f2)
  local env_var=$(echo "$data" | cut -d':' -f3)
  local int_port=$(echo "$data" | cut -d':' -f4)
  local ext_port=$(get_port "$env_var" "$int_port")
  local pid_file="$PID_DIR/${key}.pid"

  if [ -f "$pid_file" ]; then
    echo "⚠️  Туннель для '$key' уже запущен (PID: $(cat $pid_file))"
    return
  fi

  if lsof -Pi :"$ext_port" -sTCP:LISTEN -t >/dev/null ; then
    echo "❌ Конфликт: Порт $ext_port на вашем Маке уже занят другим приложением!"
    return
  fi

  kubectl port-forward service/"$svc_name" "$ext_port":"$int_port" > /dev/null 2>&1 &
  echo $! > "$pid_file"
  echo "✅ Открыта дверь: localhost:$ext_port ➡️ service/$svc_name:$int_port"
}

stop_tunnel() {
  local key=$1
  local pid_file="$PID_DIR/${key}.pid"
  if [ -f "$pid_file" ]; then
    local pid=$(cat "$pid_file")
    kill "$pid" > /dev/null 2>&1
    rm -f "$pid_file"
    echo "🛑 Туннель для '$key' успешно закрыт."
  else
    echo "ℹ️  Туннель для '$key' не был запущен."
  fi
}

case "$1" in
  start)
    shift
    if [ $# -eq 0 ]; then
      echo "🚀 Запуск ВСЕХ туннелей из .env..."
      for item in "${SERVICES_DATA[@]}"; do
        local key=$(echo "$item" | cut -d':' -f1)
        start_tunnel "$key"
      done
    else
      echo "🚀 Выборочный запуск туннелей..."
      for key in "$@"; do start_tunnel "$key"; done
    fi
    ;;
  stop)
    shift
    if [ $# -eq 0 ]; then
      echo "🛑 Гасим абсолютно ВСЕ активные туннели..."
      for file in "$PID_DIR"/*.pid(N); do
        if [ -e "$file" ]; then
          local key=$(basename "$file" .pid)
          stop_tunnel "$key"
        fi
      done
    else
      echo "🛑 Выборочное закрытие туннелей..."
      for key in "$@"; do stop_tunnel "$key"; done
    fi
    ;;
  status)
    echo "📊 Статус активных туннелей Kubernetes:"
    local found=0
    for file in "$PID_DIR"/*.pid(N); do
      if [ -e "$file" ]; then
        local key=$(basename "$file" .pid)
        local data=$(find_service_data "$key")
        local svc_name=$(echo "$data" | cut -d':' -f2)
        local env_var=$(echo "$data" | cut -d':' -f3)
        local int_port=$(echo "$data" | cut -d':' -f4)
        local ext_port=$(get_port "$env_var" "$int_port")
        echo "  • [$key] работает на localhost:$ext_port (PID: $(cat $file))"
        found=1
      fi
    done
    [ $found -eq 0 ] && echo "  Нет active туннелей."
    ;;
  *)
    echo "Использование:"
    echo "  ./scripts/tunnel.sh start                 - Запустить ВСЕ"
    echo "  ./scripts/tunnel.sh start service1 s2     - Запустить ТОЛЬКО указанные"
    echo "  ./scripts/tunnel.sh stop                  - Остановить ВСЕ"
    echo "  ./scripts/tunnel.sh status                - Показать запущенные"
    exit 1
    ;;
esac
