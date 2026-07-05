=== INFRASTRUCTURE DEPLOYMENT COMPLETED IN NAMESPACE $TARGET_NAMESPACE ===
NOTICE: If this is the initial deployment of the environment, perform Vault configuration manually:

1. Initialize Vault cluster cores and save generated root tokens and unseal keys:
   kubectl exec -it $(kubectl get pods -n $TARGET_NAMESPACE -l app=vault -o jsonpath='{.items[0].metadata.name}') -n $TARGET_NAMESPACE -c vault -- vault operator init -key-shares=1 -key-threshold=1

2. Unseal the Vault instance by passing the newly generated Unseal Key 1:
   kubectl exec -it $(kubectl get pods -n $TARGET_NAMESPACE -l app=vault -o jsonpath='{.items[0].metadata.name}') -n $TARGET_NAMESPACE -c vault -- vault operator unseal <YOUR_NEW_UNSEAL_KEY_1>

3. Authorize CLI session with your newly generated Initial Root Token:
   kubectl exec -it $(kubectl get pods -n $TARGET_NAMESPACE -l app=vault -o jsonpath='{.items[0].metadata.name}') -n $TARGET_NAMESPACE -c vault -- vault login <YOUR_INITIAL_ROOT_TOKEN>

4. Create restricted ACL policy for core application:
   kubectl exec -i $(kubectl get pods -n $TARGET_NAMESPACE -l app=vault -o jsonpath='{.items[0].metadata.name}') -n $TARGET_NAMESPACE -c vault -- sh -c 'export VAULT_ADDR="http://127.0.0.1:8200" && vault policy write core-read-policy - <<EOP
path "secret/data/progressive-core" {
  capabilities = ["read"]
}
EOP'

5. Generate restricted secure App Token bound to the policy:
   kubectl exec -it $(kubectl get pods -n $TARGET_NAMESPACE -l app=vault -o jsonpath='{.items[0].metadata.name}') -n $TARGET_NAMESPACE -c vault -- sh -c 'export VAULT_ADDR="http://127.0.0.1:8200" && vault token create -policy=core-read-policy -ttl=876000h -orphan'

6. SECURELY SAVE GENERATED TOKENS:
   - Save the newly generated App Token (starts with hvs.CAES...) to GitLab CI/CD Variables as 'CORE_VAULT_TOKEN'
   - Save the generated Unseal Key 1 to GitLab CI/CD Variables as 'VAULT_UNSEAL_KEY'
   - SAVE THE INITIAL ROOT TOKEN TO YOUR PERSONAL SECURE PASSWORD MANAGER (Do not put Root Token into GitLab!)

=== Once parameters are updated, proceed to execute the 'deploy-dev' job ===
