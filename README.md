# sentinel-prodops-agent
Production support assistant. Not yet compiled or production-hardened.

## Run
Needs JDK 21, Maven, Docker. `OPENAI_API_KEY` is always required (embeddings).

    docker compose up -d
    export OPENAI_API_KEY=... ANTHROPIC_API_KEY=...   # or LLM_PROVIDER=openai
    export APP_API_KEY=... APPROVAL_API_KEY=...       # use different values
    mvn spring-boot:run

Page: http://localhost:8080 . Swagger: /swagger-ui.html (add the X-API-Key header with curl).

    curl -X POST localhost:8080/api/v1/simulate -H "X-API-Key: $APP_API_KEY"

## API (`/api/v1`)
incidents, incidents/group, incidents/{id}/resolve, incidents/{id}/audit, escalations, post-deployment,
war-room, sla/contention, sla/plan, comms/{id}, agents/{agent}/{id}, simulate, approvals, approvals/{id}/approve

## Optional integrations
SPLUNK_URL, SPLUNK_TOKEN, PROMETHEUS_URL, ELASTIC_URL, ELASTIC_API_KEY, DATADOG_URL, DATADOG_API_KEY,
DATADOG_APP_KEY, DEPLOY_REGISTRY_URL, ITSM_URL, ACTION_WEBHOOK_URL.
Unconfigured sources return SIMULATED data or "not configured".

## Limits
Shared keys, not user accounts or roles. `/mcp` is unauthenticated: keep the app on localhost.
The webhook performs real actions if your automation does.
