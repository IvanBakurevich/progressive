registry:
  secrets:
    token: "$REGISTRY_TOKEN"

coreService:
  secrets:
    vaultToken: "$CORE_VAULT_TOKEN"

corePostgres:
  secrets:
    password: "$CORE_DB_PASSWORD"

keycloakPostgres:
  secrets:
    password: "$KEYCLOAK_DB_PASSWORD"

keycloak:
  secrets:
    clientSecret: "$KEYCLOAK_CLIENT_SECRET"
    adminPassword: "$KEYCLOAK_ADMIN_PASSWORD"

vault:
  secrets:
    unsealKey: "$VAULT_UNSEAL_KEY"
