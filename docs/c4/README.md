# C4 architecture
## C1: System context
```mermaid
flowchart LR
 Lead[Support Lead] --> S[Sentinel]
 S --> LLM[Anthropic chat / OpenAI chat and embeddings]
 S --> Obs[Splunk, Prometheus, Elasticsearch, Datadog]
 S --> Ops[Deployment registry, ITSM]
 S -->|approved actions| Hook[Automation webhook]
```
## C2: Containers
```mermaid
flowchart LR
 Browser[War-room page] -->|REST + API key| App[Spring Boot app: REST, MCP server and client]
 App --> DB[(PostgreSQL 17 + pgvector: knowledge, incidents, approvals, audit)]
 App -->|MCP over HTTP, localhost| App
```
## C3: Components
```mermaid
flowchart TB
 API[Controllers] --> Sup[ProdOpsSupervisorAgent]
 API --> Gate[EscalationGatekeeper] & SLA[ParallelSlaOrchestrator] & PD[PostDeploymentTriage] & WR[P1WarRoomCommander]
 Sup --> Engine[SeverityAndSlaEngine] & Route[TeamRouting] & RAG[QuestionAnswerAdvisor] & Agents[AgentOrchestrator]
 Agents --> Tools[MCP tools]
 SLA --> Comms[ClientCommsAgent] --> Appr[ApprovalService]
 PD --> Appr --> Exec[ActionExecutor]
 Appr --> Audit[Audit]
```
## Key decisions
- Rules set the severity floor; the model can only raise it.
- LLM agents advise; they do not mark L1/L2 checks as done.
- External actions run only after approval.
