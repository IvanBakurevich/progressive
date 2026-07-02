registry:
  secrets:
    token: "$REGISTRY_TOKEN"

corePostgres:
  secrets:
    password: "$CORE_DB_PASSWORD"

keycloakPostgres:
  secrets:
    password: "$KEYCLOAK_DB_PASSWORD"

keycloak:
  secrets:
    clientSecret: "$KEYCLOAK_CLIENT_SECRET"

vault:
  secrets:
    coreToken: "$VAULT_CORE_TOKEN"
    unsealKey: "$VAULT_UNSEAL_KEY"
