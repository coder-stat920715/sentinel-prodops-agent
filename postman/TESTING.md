# Testing Sentinel with Postman

## 1. Prerequisites
JDK 21, Maven, Docker Desktop (running), Postman, an OpenAI API key (needed at startup for embeddings), and an Anthropic key if that is your chat provider.

## 2. Start the application (Windows Command Prompt, project folder)
    docker compose up -d
    set OPENAI_API_KEY=your-openai-key
    set ANTHROPIC_API_KEY=your-anthropic-key
    set APP_API_KEY=change-me-operator
    set APPROVAL_API_KEY=change-me-approver
    mvn spring-boot:run

To use OpenAI for chat instead: `set LLM_PROVIDER=openai`.
Leave `ACTION_WEBHOOK_URL` unset while testing, so approvals execute nothing.
Leave the Splunk, Prometheus and other integration variables unset to get simulated data.
Wait for the "Started SentinelApplication" log line.

## 3. Import and configure
1. Postman > Import > choose `sentinel.postman_collection.json`.
2. Open the collection > Variables. Set `operatorKey` and `approverKey` to the values from step 2, then Save.
3. In Settings > General, set the request timeout to 0 (no limit); LLM requests can be slow.

## 4. Run, in this order
Use **Run collection**, or send requests one by one from the top.

| Folder | What it proves | Expected |
|---|---|---|
| 1 Smoke and security | App is up, keys are enforced, input is validated | 200 UP, 401, 401, 400 |
| 2 Rules and workflows | Simulation, grouping, SLA burn, P2 plan, war room, post-deployment, L1/L2 gate, audit | All tests green; unknown ticket gives 404 |
| 3 Approvals | Human-in-the-loop gate | Operator key gets 401, approver key approves, audit records it |
| 4 LLM and RAG | Classification, citations, client draft, four agents, L3 dossier | 200; wording differs between runs |
| 5 MCP server | Handshake, tool list, tool calls | Seven tools listed; data marked SIMULATED |

Folder 3 needs `approvalId`, which "Post-deploy: kill switch" in folder 2 saves.
Folder 5 needs `mcpSession`, which "Initialize" saves.
Folder 4 costs API credits; skip it by unticking it in the runner.

## 5. Manual checks
- **SLA watcher:** DEMO-2 and DEMO-3 are P2 (4h window). After 2h of uptime, the log shows `SLA alert` and a client draft appears in List approvals. Demo tickets keep their original open time across restarts.
- **Dashboard:** open http://localhost:8080 and enter both keys.
- **Database:** `docker compose exec postgres psql -U sentinel -d sentinel -c "select id,severity,tier,status,sla_state from incident limit 10;"`

## 6. Troubleshooting
| Symptom | Likely cause |
|---|---|
| Every request is 401 | Keys in Postman differ from the ones set in the app's window |
| Startup fails on embeddings | `OPENAI_API_KEY` missing or invalid |
| Connection to 5432 refused | Docker is not running, or `docker compose up -d` was skipped |
| Folder 4 returns 500 | Check the app log for the first `Caused by:` (model name, key, quota, MCP client) |
| `cites knowledge` fails | Runbook ingestion did not run; check the startup log |
| 400 on a workflow call | Send every field shown in the sample body |

## 7. Reset
    docker compose down
    docker compose up -d
If data survives, use `docker compose down -v` (deletes the database).

## 8. Command line (optional)
    npx newman run sentinel.postman_collection.json --env-var operatorKey=change-me-operator --env-var approverKey=change-me-approver
