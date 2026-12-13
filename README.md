# Sentinel ProdOps Agent (`sentinel-prodops-agent`)

> **Enterprise Agentic AI Production Support & Incident Command Platform for Insurance Operations**  
> Built with **Java 21 (Virtual Threads)**, **Spring Boot 4.2.0**, **Spring AI 2.1.0**, **Model Context Protocol (MCP)**, and **PostgreSQL 17 + `pgvector` RAG**.

[![Java](https://img.shields.io/badge/Java-21%20LTS%20(Virtual%20Threads)-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?style=flat&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.1.0%20GA-6DB33F?style=flat&logo=spring&logoColor=white)](https://docs.spring.io/spring-ai/reference/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL%2017-pgvector%20HNSW-336791?style=flat&logo=postgresql&logoColor=white)](https://github.com/pgvector/pgvector)
[![Protocol](https://img.shields.io/badge/Protocol-MCP%20(Model%20Context%20Protocol)-black?style=flat)](https://modelcontextprotocol.io/)

---

## Table of Contents
1. [Executive Overview](#1-executive-overview)
2. [High-Level & Low-Level Architecture: The Four C's (C4 Model)](#2-high-level--low-level-architecture-the-four-cs-c4-model)
   - [Level 1: System Context Diagram (C1)](#level-1-system-context-diagram-c1)
   - [Level 2: Container Diagram (C2)](#level-2-container-diagram-c2)
   - [Level 3: Component Diagram (C3)](#level-3-component-diagram-c3)
   - [Level 4: Code-Level Class & Execution Diagram (C4)](#level-4-code-level-class--execution-diagram-c4)
3. [Deep-Dive Component & Microservice Specifications (6-Parameter Matrix)](#3-deep-dive-component--microservice-specifications-6-parameter-matrix)
   - [3.1 ProdOps Supervisor & Multi-Agent Orchestrator](#31-prodops-supervisor--multi-agent-orchestrator)
   - [3.2 Observability & ITSM MCP Tool Server (`ObservabilityMcpTools`)](#32-observability--itsm-mcp-tool-server-observabilitymcptools)
   - [3.3 RAG Knowledge & Runbook Engine (`RunbookRagService`)](#33-rag-knowledge--runbook-engine-runbookragservice)
   - [3.4 Severity Classification & SLA Policy Engine (`SeverityAndSlaEngine`)](#34-severity-classification--sla-policy-engine-severityandslaengine)
   - [3.5 Priority Team Router & Parallel P2 SLA Orchestrator](#35-priority-team-router--parallel-p2-sla-orchestrator)
   - [3.6 L1 -> L2 -> L3 Escalation Gatekeeper & P1 War-Room Commander](#36-l1---l2---l3-escalation-gatekeeper--p1-war-room-commander)
   - [3.7 Post-Deployment Triage & Human-in-the-Loop (HITL) Approval Gateway](#37-post-deployment-triage--human-in-the-loop-hitl-approval-gateway)
4. [End-to-End Operational Workflows](#4-end-to-end-operational-workflows)
5. [Java & Microservices Design Patterns Used](#5-java--microservices-design-patterns-used)
6. [Production Support Lead Interview Playbook (Chubb / Capgemini Edition)](#6-production-support-lead-interview-playbook-chubb--capgemini-edition)
7. [Quickstart & Local Deployment](#7-quickstart--local-deployment)

---

## 1. Executive Overview

**Sentinel ProdOps Agent** is an enterprise-grade, human-supervised Agentic AI platform engineered to help a **Java Production Support Lead** manage **500+ monthly production incidents and defects** across mission-critical insurance domains (**Policy Administration, Claims Processing, Underwriting, and Billing**).

Rather than acting as a passive chatbot, Sentinel functions as an **autonomous L1/L2 triage engineer and Incident Commander** equipped with:
- **Standardized Tool Execution via Model Context Protocol (MCP):** Queries **Splunk**, **Grafana/Prometheus**, **Kibana (ELK)**, **Datadog APM**, **Deployment Registries**, and **ITSM (ServiceNow/Jira)** through strongly typed `@Tool` contracts.
- **Retrieval-Augmented Generation (RAG) over `pgvector`:** Grounds every root-cause hypothesis in verified insurance Standard Operating Procedures (SOPs), Known Error Database (KEDB) records, and historical post-mortems.
- **Deterministic SLA & Escalation Governance:** Enforces strict **P1–P4 SLA timers**, **L1 $\rightarrow$ L2 $\rightarrow$ L3 progression gates**, **dual-P2 SLA burn-rate balancing**, and **P1 War-Room mitigation checklists**.
- **Human-in-the-Loop (HITL) Safety:** Executes read-only diagnostics autonomously while routing high-impact mutations (production rollbacks, executive emails, L3 leadership paging) to a mandatory approval queue.

---

## 2. High-Level & Low-Level Architecture: The Four C's (C4 Model)

### Level 1: System Context Diagram (C1)
*Illustrates how `sentinel-prodops-agent` fits into the broader enterprise insurance ecosystem and interacts with external users and telemetry platforms.*

```mermaid
C4Context
    title System Context Diagram (C1) - Sentinel ProdOps Agent

    Person(lead, "Production Support Lead", "Manages 500+ monthly incidents, oversees P1 war-rooms, approves rollbacks & client comms.")
    Person(l1l2, "L1 / L2 Support Engineers", "Executes guided runbooks, validates workarounds, monitors SLA dashboards.")
    Person(l3, "L3 Core Engineering", "Receives verified code-defect escalation dossiers with stack traces & reproduction payloads.")
    Person(client, "Insurance Business / Client", "Reports post-deployment issues and receives SLA status updates.")

    System(sentinel, "Sentinel ProdOps Agent", "Java 21 + Spring Boot 4.2 + Spring AI 2.1 multi-agent system automating triage, log correlation, SLA routing, and RCA drafting.")

    System_Ext(itsm, "ITSM (ServiceNow / Jira)", "Source of P1-P4 incident tickets and CMDB change records.")
    System_Ext(obs, "Observability Stack", "Splunk, Grafana/Prometheus, Kibana (ELK), and Datadog APM.")
    System_Ext(cicd, "Release & Feature Flag Registry", "Tracks microservice deployments, commit hashes, and toggle states.")
    System_Ext(llm, "Enterprise LLM Gateway", "Anthropic Claude / OpenAI models accessed via Spring AI ChatClient.")

    Rel(client, itsm, "Logs incident / post-release complaint")
    Rel(itsm, sentinel, "Streams incoming incidents via REST / Webhook")
    Rel(lead, sentinel, "Reviews triage, commands P1 war-rooms, approves HITL actions")
    Rel(l1l2, sentinel, "Consumes L1/L2 diagnostic packets & runbook steps")
    Rel(sentinel, l3, "Dispatches verified L3 Escalation Dossiers")
    Rel(sentinel, obs, "Queries logs, metrics, traces via MCP Tools")
    Rel(sentinel, cicd, "Correlates deployment timestamps & feature flags via MCP")
    Rel(sentinel, llm, "Performs multi-step reasoning, classification & synthesis")
```

---

### Level 2: Container Diagram (C2)
*Zooms into the deployable runtime containers within the Sentinel platform boundary.*

```mermaid
C4Container
    title Container Diagram (C2) - Sentinel ProdOps Runtime Architecture

    Person(lead, "Production Support Lead", "Browser / REST API Consumer")

    Container_Boundary(sentinel_boundary, "Sentinel ProdOps Platform") {
        Container(ui, "War-Room Command Console", "HTML5 / Vanilla JS / CSS", "Real-time dashboard for P1 War-Room, Dual-P2 SLA contention, L1-L3 dossiers, and HITL approvals.")
        Container(core_app, "Sentinel Core Engine", "Java 21, Spring Boot 4.2.0, Spring AI 2.1.0", "Hosts REST APIs, Multi-Agent Supervisor, SLA Engine, MCP Client, and RAG Ingestion/Search.")
        Container(mcp_server, "Enterprise Telemetry MCP Server", "Spring AI MCP Server WebMVC", "Exposes standardized @Tool endpoints for Splunk, Grafana, Kibana, Datadog, and Deployment Registry.")
        ContainerDb(pgvector_db, "Operational & Vector Database", "PostgreSQL 17 + pgvector (HNSW)", "Stores incident state, SLA timers, HITL approval queues, engineer rosters, and 1536-dim runbook embeddings.")
    }

    System_Ext(llm_api, "Anthropic / OpenAI LLM API", "Foundation models for structured reasoning and tool calling.")

    Rel(lead, ui, "Interacts via HTTPS", "JSON / REST")
    Rel(ui, core_app, "Invokes triage, simulation & approval APIs", "REST / HTTP")
    Rel(core_app, mcp_server, "Invokes diagnostic tools via MCP Protocol", "MCP / HTTP+SSE")
    Rel(core_app, pgvector_db, "Reads/writes JPA entities & vector similarity queries", "JDBC / SQL")
    Rel(core_app, llm_api, "Sends prompts, RAG context & tool schemas", "HTTPS / TLS 1.3")
```

---

### Level 3: Component Diagram (C3)
*Decomposes the `Sentinel Core Engine` container into internal Spring-managed functional components.*

```mermaid
C4Component
    title Component Diagram (C3) - Sentinel Core Engine Internals

    Container_Boundary(core, "Sentinel Core Engine (com.prodops.sentinel)") {
        Component(api_ctrl, "Incident & WarRoom REST Controllers", "Spring WebMVC", "Exposes /api/v1/incidents, /war-room, /parallel-p2, /post-deploy, and /approvals.")
        Component(supervisor, "ProdOpsSupervisorAgent", "Spring AI ChatClient", "Central orchestrator routing incidents across specialized sub-agents and aggregating execution traces.")
        Component(triage_agent, "TriageAndClassificationAgent", "Spring AI + Rules", "Determines P1-P4 severity, domain affinity, and deduplicates recurring symptoms.")
        Component(sla_engine, "SeverityAndSlaEngine & ParallelSlaOrchestrator", "Java 21 Domain Service", "Calculates SLA deadlines, burn rates (elapsed/window), and resolves dual-P2 contention.")
        Component(team_router, "TeamRoutingAgent", "Deterministic + AI Scorer", "Matches incidents to L1/L2/L3 engineers by domain skill, shift window, and active load.")
        Component(escalation_gate, "EscalationGatekeeperAgent", "Spring AI State Machine", "Enforces L1 -> L2 -> L3 verification gates and builds L3 Escalation Dossiers.")
        Component(post_deploy, "PostDeploymentTriageAgent", "Spring AI + MCP", "Correlates user complaints against deployment windows and recommends rollback vs. hotfix.")
        Component(p1_commander, "P1WarRoomCommander", "Spring AI + Virtual Threads", "Runs parallel diagnostic tracks, generates 15-min exec updates & 5-Whys RCA.")
        Component(rag_service, "RunbookRagService", "Spring AI VectorStore", "Chunks SOP/KEDB Markdown files, embeds via pgvector, and applies QuestionAnswerAdvisor.")
        Component(mcp_client, "McpToolClientAdapter", "Spring AI MCP Client", "Bridges ChatClient tool callbacks to Splunk, Grafana, Kibana, Datadog, and CI/CD MCP tools.")
        Component(hitl_service, "ApprovalGuardrailService", "Spring Data JPA", "Intercepts mutating actions (rollbacks, client emails) into PendingApprovalAction records.")
    }

    Rel(api_ctrl, supervisor, "Delegates incident payload")
    Rel(supervisor, triage_agent, "1. Classifies severity & domain")
    Rel(supervisor, sla_engine, "2. Computes SLA & contention")
    Rel(supervisor, team_router, "3. Assigns optimal engineer")
    Rel(supervisor, escalation_gate, "4. Runs L1/L2 checks & L3 gate")
    Rel(supervisor, post_deploy, "5. Checks release correlation")
    Rel(supervisor, p1_commander, "6. Activates if Severity == P1")
    Rel(escalation_gate, mcp_client, "Queries logs & metrics")
    Rel(escalation_gate, rag_service, "Retrieves KEDB & SOP matches")
    Rel(post_deploy, hitl_service, "Queues rollback / client comms")
```

---

### Level 4: Code-Level Class & Execution Diagram (C4)
*Shows exact Java 21 package structures, sealed domain hierarchies, records, and method contracts.*

```mermaid
classDiagram
    class ProdOpsSupervisorAgent {
        -ChatClient chatClient
        -SeverityAndSlaEngine slaEngine
        -TeamRoutingAgent teamRouter
        -EscalationGatekeeperAgent escalationGatekeeper
        -PostDeploymentTriageAgent postDeployAgent
        -P1WarRoomCommander p1Commander
        -ApprovalGuardrailService hitlService
        +analyzeIncident(IncidentRequest req) IncidentAnalysisReport
        +handleParallelP2(List~IncidentRequest~ p2Batch) ContentionResolutionPlan
    }

    class IncidentAnalysisReport {
        <<Java 21 Record>>
        +String incidentId
        +Severity severity
        +SupportTier assignedTier
        +String assignedEngineer
        +SlaTracker slaTracker
        +TelemetryCorrelation telemetry
        +List~RunbookCitation~ ragCitations
        +EscalationDossier l3Dossier
        +WarRoomPlan warRoomPlan
        +List~PendingApprovalAction~ pendingApprovals
    }

    class Severity {
        <<Enumeration>>
        P1_CRITICAL
        P2_HIGH
        P3_MEDIUM
        P4_LOW
    }

    class SupportTier {
        <<Enumeration>>
        L1_SERVICE_DESK
        L2_APP_SUPPORT
        L3_CORE_ENGINEERING
    }

    class ObservabilityMcpTools {
        +querySplunkLogs(String correlationId, String serviceName) SplunkSearchResult
        +fetchGrafanaMetrics(String serviceName, int windowMinutes) GrafanaHealthSnapshot
        +searchKibanaStackTraces(String serviceName, String exceptionClass) KibanaTraceSummary
        +inspectDatadogApm(String serviceName, String operation) DatadogApmReport
        +getRecentDeployments(String serviceName, int lookbackHours) List~DeploymentEvent~
    }

    class EscalationGatekeeperAgent {
        +evaluateTierProgression(IncidentContext ctx) TierEvaluationResult
        -verifyL1Checklist(IncidentContext ctx) boolean
        -verifyL2Diagnostics(IncidentContext ctx) boolean
        -buildL3Dossier(IncidentContext ctx) EscalationDossier
    }

    ProdOpsSupervisorAgent --> IncidentAnalysisReport : produces
    ProdOpsSupervisorAgent --> EscalationGatekeeperAgent : orchestrates
    EscalationGatekeeperAgent --> ObservabilityMcpTools : invokes via MCP
    IncidentAnalysisReport --> Severity
    IncidentAnalysisReport --> SupportTier
```

---

## 3. Deep-Dive Component & Microservice Specifications (6-Parameter Matrix)

Every architectural component in `sentinel-prodops-agent` is engineered against six enterprise production criteria.

---

### 3.1 ProdOps Supervisor & Multi-Agent Orchestrator
*Package: `com.prodops.sentinel.agent.ProdOpsSupervisorAgent`*

1. **Primary Purpose & Key Responsibilities:**
   - Acts as the central control plane and cognitive router for every incoming production incident, batch triage run (500+ monthly tickets), or post-deployment escalation.
   - Coordinates specialized sub-agents (`Triage`, `SLA`, `Routing`, `Escalation`, `PostDeploy`, `P1WarRoom`, `ClientComms`) in a deterministic-first, AI-augmented pipeline, ensuring zero hallucinated SLA calculations while preserving deep contextual reasoning.
2. **Measuring Success (KPIs):**
   - **Mean Time to Triage (MTTT):** $< 12\text{ seconds}$ per incident (down from $18\text{ minutes}$ manual triage).
   - **Triage Accuracy Rate:** $\ge 94\%$ agreement with Senior Production Support Lead severity/tier decisions.
   - **Monthly Throughput Capacity:** Sustainably processes $500\text{–}2,000+$ incidents/month without thread starvation.
3. **Data Flow, Response Times & Failure Impact:**
   - **Input:** `IncidentRequest` JSON payload (ticket ID, summary, description, reporter, affected service, timestamps).
   - **Flow:** REST Controller $\rightarrow$ Supervisor $\rightarrow$ Parallel Virtual Thread fan-out (MCP telemetry + RAG search) $\rightarrow$ Deterministic SLA/Routing $\rightarrow$ LLM Synthesis $\rightarrow$ `IncidentAnalysisReport`.
   - **Response Time:** $2.5\text{s} – 6.0\text{s}$ end-to-end (p95); $< 200\text{ms}$ for deterministic fallback mode.
   - **Failure Impact:** If the external LLM provider times out or rate-limits, the Supervisor gracefully degrades to **Deterministic Rule Mode**—still classifying severity via keyword/impact rules, calculating SLAs, assigning engineers, and returning raw MCP logs so support operations never halt.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** Java 21 Virtual Threads (`Project Loom`), Spring Boot `4.2.0`, Spring AI `2.1.0` `ChatClient` Advisors, Jackson 3 (`tools.jackson`).
   - **Advantages:** Combines deterministic business rules (100% predictable SLAs) with LLM semantic reasoning; eliminates blocking I/O bottlenecks via virtual threads.
   - **Limitations:** Multi-step tool-calling loops consume higher LLM token budgets ($1.5\text{k}–4\text{k}$ tokens/incident) compared to single-shot classification.
5. **Scalability & Performance Targets:**
   - Stateless application tier scales horizontally behind a load balancer; virtual threads allow $1,000+$ concurrent I/O-bound LLM/MCP calls on a single 2-vCPU container with $< 512\text{ MB}$ heap overhead.
6. **Security, Reliability & Compliance:**
   - Applies PII/PCI-DSS redaction (`PolicyNumber`, `SSN`, `CreditCard` regex masking) before transmitting ticket descriptions to external LLMs; writes immutable audit logs of every agent decision step for insurance regulatory audits (SOX / NYDFS 23 NYCRR 500).

---

### 3.2 Observability & ITSM MCP Tool Server (`ObservabilityMcpTools`)
*Package: `com.prodops.sentinel.mcp`*

1. **Primary Purpose & Key Responsibilities:**
   - Exposes enterprise monitoring, log analytics, APM, and release-tracking capabilities as standardized **Model Context Protocol (MCP)** `@Tool` definitions so the AI agent can autonomously gather empirical evidence before making recommendations.
2. **Measuring Success (KPIs):**
   - **Tool Execution Latency:** $< 400\text{ms}$ per MCP tool invocation (p95).
   - **Diagnostic Evidence Coverage:** $\ge 90\%$ of incidents enriched with at least two correlated telemetry signals (e.g., Splunk log + Grafana metric) prior to human review.
   - **Zero Unbounded Queries:** $100\%$ of log/metric queries bounded by time-window and `serviceName` filters.
3. **Data Flow, Response Times & Failure Impact:**
   - **Flow:** LLM emits `ToolCall` JSON $\rightarrow$ Spring AI MCP Client $\rightarrow$ MCP Server WebMVC endpoint $\rightarrow$ Splunk/Grafana/Kibana/Datadog adapters $\rightarrow$ Structured Java `record` serialized back to LLM context.
   - **Failure Impact:** If one telemetry source (e.g., Kibana) is unreachable, the tool returns a structured `TelemetryUnavailable` warning record rather than throwing an unhandled exception, allowing the agent to pivot to Splunk or Datadog.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** `spring-ai-starter-mcp-server-webmvc`, `spring-ai-starter-mcp-client`, Spring HTTP Interface Clients (`@HttpExchange`).
   - **Advantages:** Decouples AI reasoning from vendor-specific APIs; any MCP-compatible client (Claude Desktop, IDE agents, Sentinel Core) can reuse the exact same tool server.
   - **Limitations:** Requires strict schema descriptions (`@ToolParam`) so the LLM does not pass malformed SPL/Lucene queries.
5. **Scalability & Performance Targets:**
   - Read-only telemetry endpoints use connection pooling and short-lived caching (15-second TTL for Grafana metrics during P1 storms) to prevent thundering-herd queries against production Splunk indexers.
6. **Security, Reliability & Compliance:**
   - Enforces **Least-Privilege Read-Only Scopes** (the MCP server holds read-only API tokens for Splunk/Datadog/Grafana and has zero write permissions on production infrastructure); sanitizes query inputs to prevent SPL/SQL injection.

---

### 3.3 RAG Knowledge & Runbook Engine (`RunbookRagService`)
*Package: `com.prodops.sentinel.rag`*

1. **Primary Purpose & Key Responsibilities:**
   - Ingests insurance domain Standard Operating Procedures (SOPs), Known Error Database (KEDB) entries, and historical P1/P2 post-mortem RCAs into a vector database, grounding agent troubleshooting in proven institutional knowledge.
2. **Measuring Success (KPIs):**
   - **Retrieval Precision@3:** $\ge 88\%$ relevance of top-3 retrieved runbooks for known error signatures.
   - **Known-Error Deflection Rate:** $\ge 35\%$ of recurring L2 tickets resolved via RAG-surfaced workarounds without L3 escalation.
3. **Data Flow, Response Times & Failure Impact:**
   - **Ingestion Flow:** Markdown files (`src/main/resources/knowledge/*.md`) $\rightarrow$ `TokenTextSplitter` $\rightarrow$ Embedding Model $\rightarrow$ `pgvector` HNSW index with metadata (`domain`, `serviceName`, `severity`).
   - **Query Flow:** Incident symptoms + exception class $\rightarrow$ `QuestionAnswerAdvisor` cosine similarity search (`topK=4`, `similarityThreshold=0.72`) $\rightarrow$ Injected into system prompt.
   - **Response Time:** $< 85\text{ms}$ vector similarity search over $50,000+$ runbook chunks.
   - **Failure Impact:** If `pgvector` is degraded, the agent logs a `RAG_BYPASSED` flag and relies on live MCP telemetry + base engineering reasoning.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** PostgreSQL 17, `pgvector` (`HNSW` index, `COSINE_DISTANCE`), Spring AI `PgVectorStore` & `QuestionAnswerAdvisor`.
   - **Advantages:** Eliminates running a separate vector DB infrastructure (Pinecone/Chroma) by unifying relational incident state and vector embeddings inside PostgreSQL 17 with transactional ACID guarantees.
   - **Limitations:** Stale runbooks can mislead the agent if SOPs are not re-indexed upon deployment updates; mitigated via content-hash deduplication on startup.
5. **Scalability & Performance Targets:**
   - HNSW indexing (`m=16, ef_construction=64`) guarantees sub-100ms retrieval up to $1\text{M}$ document chunks with minimal memory footprint.
6. **Security, Reliability & Compliance:**
   - Metadata-based tenant/domain filtering prevents cross-account leakage (e.g., Chubb commercial underwriting runbooks never leak into unrelated client contexts); all runbooks are version-controlled in Git.

---

### 3.4 Severity Classification & SLA Policy Engine (`SeverityAndSlaEngine`)
*Package: `com.prodops.sentinel.agent` / `domain`*

1. **Primary Purpose & Key Responsibilities:**
   - Evaluates business impact, user blast radius, financial/regulatory exposure, and workaround availability to assign **P1, P2, P3, or P4** severity and compute exact **Acknowledgement, Mitigation, and Resolution SLA timestamps**.
2. **Measuring Success (KPIs):**
   - **SLA Breach Prevention Rate:** $\ge 98.5\%$ adherence on P1/P2 SLAs via proactive 50% and 75% threshold alerting.
   - **Severity Misclassification Rate:** $< 3\%$ under-classification of P1/P2 incidents.
3. **Data Flow, Response Times & Failure Impact:**
   - **Flow:** Ticket text + Grafana error-rate telemetry $\rightarrow$ Deterministic Guardrail Rules (e.g., `errorRate > 25%` or `paymentGatewayDown == true` $\implies$ automatic `P1`) + LLM contextual evaluation $\rightarrow$ `SlaTracker` persisted in PostgreSQL.
   - **Response Time:** $< 15\text{ms}$ rule evaluation.
   - **Failure Impact:** Deterministic rules execute purely in-memory with zero external dependencies, guaranteeing SLA timers start immediately upon ticket creation.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** Java 21 `sealed` interfaces, `java.time.Instant` / `Duration`, Spring Data JPA.
   - **Advantages:** Deterministic override rules prevent an LLM from ever downgrading a regulatory or payment-outage P1 into a P3.
   - **Limitations:** Business-calendar holiday schedules require periodic configuration updates in `application.yml`.
5. **Scalability & Performance Targets:**
   - Evaluates $10,000+$ tickets/minute in-memory; supports batch evaluation of 500+ monthly tickets in $< 2\text{ seconds}$ (excluding LLM enrichment).
6. **Security, Reliability & Compliance:**
   - SLA policy thresholds are immutable per incident once acknowledged unless explicitly overridden by a Production Support Lead with an audit reason.

---

### 3.5 Priority Team Router & Parallel P2 SLA Orchestrator
*Package: `com.prodops.sentinel.agent.TeamRoutingAgent` & `ParallelSlaOrchestrator`*

1. **Primary Purpose & Key Responsibilities:**
   - Assigns incoming tickets to the right support engineer based on **priority, domain affinity (`Claims`, `PolicyCore`, `Billing`, `Integrations`), active workload, and on-call shift**.
   - Resolves **multi-P2 SLA contention** when two or more P2 incidents arrive simultaneously by calculating **SLA Burn Rate** and dynamically splitting engineer capacity.
2. **Measuring Success (KPIs):**
   - **Engineer Load Balance Variance:** $< 15\%$ workload skew across active shift engineers.
   - **Dual-P2 Concurrent Resolution Success:** $100\%$ SLA compliance when 2+ P2 incidents overlap within the same 4-hour window.
   - **Duplicate Ticket Deflection:** Automatically clusters duplicate incident storms under a single Master Incident.
3. **Data Flow, Response Times & Failure Impact:**
   - **Flow:** Active `EngineerRoster` + open `Incident` counts from PostgreSQL $\rightarrow$ Weighted Affinity & Burn-Rate Scoring Engine $\rightarrow$ Primary & Secondary Owner Assignment + Automated Milestone Checkpoint Schedule (`50%`, `75%`, `90%` SLA).
   - **Response Time:** $< 50\text{ms}$.
   - **Failure Impact:** If all domain specialists are at max capacity, automatically routes to the On-Call Support Lead and flags `CAPACITY_SATURATION_ALERT`.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** Java 21 Stream Collectors, Custom PriorityComparator, Spring Data JPA pessimistic/optimistic locking (`@Version`).
   - **Advantages:** Optimistic locking prevents race conditions where two concurrent tickets get assigned to the last available engineer simultaneously.
   - **Limitations:** Relies on accurate engineer shift/PTO state in the roster table.
5. **Scalability & Performance Targets:**
   - Handles concurrent bursts of 100+ tickets during outage storms without double-booking on-call engineers.
6. **Security, Reliability & Compliance:**
   - Role-Based Access Control (RBAC) ensures only L2/L3-certified engineers are assigned production database or PII-sensitive claims tickets.

---

### 3.6 L1 -> L2 -> L3 Escalation Gatekeeper & P1 War-Room Commander
*Package: `com.prodops.sentinel.agent.EscalationGatekeeperAgent` & `P1WarRoomCommander`*

1. **Primary Purpose & Key Responsibilities:**
   - **Escalation Gatekeeper:** Enforces disciplined progression through **L1 (Service Desk/Health Checks) $\rightarrow$ L2 (Deep Log/Trace/DB Correlation & Workaround) $\rightarrow$ L3 (Core Engineering Code Fix)**, preventing premature "ticket tennis" to L3 developers. Generates a complete **L3 Escalation Dossier** when code defects are proven.
   - **P1 War-Room Commander:** Activates immediately on any P1 incident to coordinate **Mitigation-First execution** (rollback, traffic drain, circuit-breaker trip), parallel investigation tracks, **15-minute executive status updates**, and **5-Whys RCA generation**.
2. **Measuring Success (KPIs):**
   - **L3 Bounce-Back Rate:** $< 5\%$ of L3 escalations rejected for missing logs/steps (industry average is $30\text{–}40\%$).
   - **P1 Mean Time to Mitigate (MTTM):** $< 45\text{ minutes}$ (well inside the 2-hour mitigation SLA).
4. **Data Flow, Response Times & Failure Impact:**
   - **Flow:** Incident $\rightarrow$ L1 Gate Check $\rightarrow$ L2 Gate Check (MCP Splunk/Kibana/Datadog trace verification) $\rightarrow$ Gate Decision (`RESOLVE_AT_L1`, `MITIGATE_AT_L2`, or `ESCALATE_TO_L3_WITH_DOSSIER`).
   - **Response Time:** $3\text{s} – 5\text{s}$ to compile full L3 Dossier or P1 War-Room Plan.
   - **Failure Impact:** Even if automated L2 log correlation is inconclusive, the gatekeeper compiles all partial telemetry gathered so far into the dossier so L2 engineers never start from zero.
5. **Technologies, Advantages & Limitations:**
   - **Technologies:** Spring AI Structured Output (`BeanOutputConverter`), Java 21 `CompletableFuture` on Virtual Threads for parallel track execution.
   - **Advantages:** Codifies senior lead discipline into every ticket; L3 developers receive exact class/method stack traces, commit hashes, and sanitized payloads on the first handoff.
   - **Limitations:** Cannot execute intrusive production DB writes or live JVM thread dumps without HITL approval.
6. **Security, Reliability & Compliance:**
   - Automatically scrubs sensitive customer tokens/passwords from reproduction payloads inside the L3 Escalation Dossier before sharing with engineering teams.

---

### 3.7 Post-Deployment Triage & Human-in-the-Loop (HITL) Approval Gateway
*Package: `com.prodops.sentinel.agent.PostDeploymentTriageAgent` & `ApprovalGuardrailService`*

1. **Primary Purpose & Key Responsibilities:**
   - **Post-Deployment Triage:** Automatically correlates user complaints arriving after a release window against recent microservice deployments, config changes, and feature-flag toggles; compares pre- vs. post-release error metrics; recommends **Rollback vs. Feature-Flag Kill Switch vs. Hotfix**; and drafts empathetic client communications.
   - **HITL Approval Gateway:** Holds any mutating or external action in `PENDING_APPROVAL` status until the Production Support Lead explicitly approves via the UI or REST API.
2. **Measuring Success (KPIs):**
   - **Post-Release Regression Detection Time:** $< 3\text{ minutes}$ from first user complaint to deployment correlation.
   - **Unauthorized Mutation Rate:** $0\%$ (strict human sign-off required for rollbacks and external client emails).
3. **Data Flow, Response Times & Failure Impact:**
   - **Flow:** Complaint $\rightarrow$ `DeploymentMcpTool` (lookback 24h) + Grafana before/after delta $\rightarrow$ Recommendation + Drafted Client Email $\rightarrow$ Persisted as `PendingApprovalAction` $\rightarrow$ `POST /api/v1/approvals/{id}/approve`.
   - **Response Time:** $< 2.5\text{s}$ to generate correlation and approval card.
4. **Technologies, Advantages & Limitations:**
   - **Technologies:** Spring Data JPA, Spring WebMVC, Spring AI Prompt Templates.
   - **Advantages:** Protects production stability from autonomous AI overreach while accelerating human decision-making by $10\times$.
   - **Limitations:** Adds a human latency step (typically $1\text{–}3\text{ minutes}$) before rollback execution, which is intentional for enterprise governance.
5. **Scalability & Performance Targets:**
   - Supports concurrent approval queues with optimistic concurrency control so two leads cannot double-approve the same rollback.
6. **Security, Reliability & Compliance:**
   - Records `approvedBy`, `approvedAt`, `justification`, and `executionOutcome` in PostgreSQL to satisfy enterprise ITIL Change Management and audit controls.

---

## 4. End-to-End Operational Workflows

### Workflow A: Master Incident Lifecycle (Ingestion $\rightarrow$ Triage $\rightarrow$ MCP/RAG $\rightarrow$ Escalation/War-Room $\rightarrow$ HITL)

```mermaid
sequenceDiagram
    autonumber
    actor User as Insurance Client / ITSM
    participant API as IncidentController
    participant Sup as ProdOpsSupervisorAgent
    participant SLA as SeverityAndSlaEngine
    participant MCP as ObservabilityMcpTools
    participant RAG as RunbookRagService (pgvector)
    participant Gate as EscalationGatekeeperAgent
    participant HITL as ApprovalGuardrailService
    actor Lead as Production Support Lead

    User->>API: POST /api/v1/incidents (Ticket Payload)
    API->>Sup: analyzeIncident(request)
    Sup->>SLA: classifySeverityAndComputeSla(request)
    SLA-->>Sup: Severity (P1-P4) + SLA Deadlines

    par Parallel Evidence Gathering (Virtual Threads)
        Sup->>MCP: querySplunkLogs() & fetchGrafanaMetrics()
        MCP-->>Sup: Error Rates, 5xx Spikes, Correlation Logs
    and
        Sup->>MCP: searchKibanaStackTraces() & inspectDatadogApm()
        MCP-->>Sup: Exception Signature & Slow DB Queries
    and
        Sup->>RAG: retrieveRelevantRunbooks(symptoms, service)
        RAG-->>Sup: Top-K KEDB & SOP Citations
    end

    Sup->>Gate: evaluateTierProgression(evidence, ragCitations)
    alt Resolved at L1/L2 via Known Workaround
        Gate-->>Sup: Mitigation Steps + Drafted Client Update
    else Proven Code / Concurrency / Schema Bug
        Gate-->>Sup: Complete L3 Escalation Dossier
    end

    opt Severity == P1_CRITICAL
        Sup->>Sup: P1WarRoomCommander.activateWarRoom()
        Sup->>HITL: Queue Rollback / Exec Bridge Action
    end

    Sup->>HITL: Queue Client Communication Draft
    Sup-->>API: IncidentAnalysisReport (200 OK)
    API-->>Lead: Render in War-Room Console
    Lead->>API: POST /api/v1/approvals/{id}/approve
    API->>HITL: Execute Approved Action & Log Audit Trail
```

### Workflow B: Post-Deployment User Complaint Correlation
1. **Trigger:** A user reports *"Policy endorsement quotes are failing with HTTP 502 after tonight's release."*
2. **Release Lookup:** `PostDeploymentTriageAgent` invokes `getRecentDeployments("policy-endorsement-service", 24)` via MCP and detects release `v4.18.2` deployed 42 minutes ago (commit `9f3a1c8`, feature flag `ff.endorsement.async-rating=true`).
3. **Before/After Telemetry Delta:** Queries Grafana & Datadog comparing the 60 minutes *before* `v4.18.2` ($0.08\%$ 5xx rate, $210\text{ms}$ p95) vs. *after* `v4.18.2` ($18.4\%$ 5xx rate, `TimeoutException` on downstream rating engine).
4. **Actionable Recommendation:** Recommends toggling off feature flag `ff.endorsement.async-rating` immediately (zero-downtime mitigation) instead of a full binary rollback, drafts a clear client acknowledgement email with a 30-minute restoration ETA, and places both actions in the **HITL Approval Queue**.

---

## 5. Java & Microservices Design Patterns Used

### Java 21 & Object-Oriented Design Patterns
| Design Pattern | Where Implemented | Architectural Benefit |
| :--- | :--- | :--- |
| **Supervisor / Mediator Pattern** | `ProdOpsSupervisorAgent` | Decouples sub-agents (`Triage`, `SLA`, `Routing`, `Escalation`, `WarRoom`) so each focuses on a single responsibility while the Supervisor coordinates workflow order. |
| **Strategy Pattern** | `SeverityAndSlaEngine` & `ParallelSlaOrchestrator` | Encapsulates interchangeable prioritization algorithms (Severity-based, SLA Burn-Rate-based, Financial-Impact-based) cleanly behind policy interfaces. |
| **Chain of Responsibility** | `EscalationGatekeeperAgent` (`L1 -> L2 -> L3`) | Passes an incident sequentially through L1 validation, L2 deep telemetry verification, and L3 code-defect gating; halts escalation as soon as a tier can resolve/mitigate. |
| **Adapter / Facade Pattern** | `ObservabilityMcpTools` & `McpToolClientAdapter` | Wraps heterogeneous external APIs (Splunk SPL, Grafana PromQL, Kibana Lucene, Datadog APM) behind uniform `@Tool` Java interfaces. |
| **Command / Memento Pattern** | `PendingApprovalAction` & `ApprovalGuardrailService` | Encapsulates proposed mutating actions (rollbacks, emails, L3 pages) as persistent state objects that can be inspected, approved, or rejected later. |
| **Builder & Immutable Data Carrier** | Java 21 `record`s (`IncidentAnalysisReport`, `EscalationDossier`) | Guarantees thread-safe, immutable data transfer across Virtual Threads and clean Jackson 3 JSON serialization. |

### Microservices & Cloud-Native Design Patterns
| Microservice Pattern | Where Implemented | Architectural Benefit |
| :--- | :--- | :--- |
| **Model Context Protocol (MCP) Tool Server** | `spring-ai-starter-mcp-server-webmvc` | Standardizes cross-service AI tool invocation over HTTP/SSE, allowing multiple AI agents to share observability integrations safely. |
| **Retrieval-Augmented Generation (RAG)** | `RunbookRagService` + `pgvector` | Grounds stateless LLM calls in dynamic institutional runbooks and KEDBs without fine-tuning model weights. |
| **Human-in-the-Loop (HITL) Saga / Approval Gate** | `ApprovalGuardrailService` | Prevents automated cascading failures by requiring human confirmation before committing state-mutating compensating actions. |
| **Graceful Degradation / Fallback Pattern** | `ProdOpsSupervisorAgent` | Falls back to deterministic Java SLA/routing rules and raw MCP logs if the external LLM API experiences latency spikes or outages. |
| **Scatter-Gather (Parallel Fan-Out)** | Virtual Threads in `ProdOpsSupervisorAgent` & `P1WarRoomCommander` | Concurrently queries Splunk, Grafana, Kibana, Datadog, and `pgvector` in parallel, reducing total triage latency from sequential sum ($\sim 15\text{s}$) to max single call ($\sim 3\text{s}$). |
| **Transactional Outbox / Audit Log** | PostgreSQL 17 JPA Entities | Ensures every incident state transition, SLA calculation, and human approval is durably persisted in ACID storage. |

---

## 6. Production Support Lead Interview Playbook (Chubb / Capgemini Edition)

Below are crisp, lead-level interview answers structured using the **STAR + Architecture Mapping** approach, showing both your real-world production support leadership and how you engineered `sentinel-prodops-agent` to automate these exact workflows.

---

### Q1: What production monitoring tools have you used (Grafana, Splunk, Kibana, Datadog), and how do you use them together during an incident?
* **Lead-Level Interview Answer:**
  > *"In an enterprise insurance microservices environment, each monitoring tool answers a different operational question, so I use them in a correlated triage funnel rather than in isolation:*
  > 1. **Grafana / Prometheus (The 'What & When'):** *My first stop for Golden Signals—HTTP 5xx error spikes, p95/p99 API latency, JVM heap/GC pauses, and Kubernetes pod restarts—to pinpoint the exact blast radius and start time.*
  > 2. **Datadog APM (The 'Where'):** *Used for distributed service maps and flame graphs to isolate whether latency is inside our Java microservice, a downstream vendor (like a credit/MVR bureau), or a slow PostgreSQL/Oracle query.*
  > 3. **Splunk (The 'Business Impact'):** *Used to search structured business logs by `correlationId`, `policyNumber`, or `claimId` so I can quantify exact financial impact (e.g., '142 commercial auto policies stuck in binding state').*
  > 4. **Kibana / ELK (The 'Root Exception'):** *Used to inspect full multi-line Java stack traces and thread dumps across containers to distinguish infrastructure timeouts from application code defects."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented inside `ObservabilityMcpTools.java` (`querySplunkLogs`, `fetchGrafanaMetrics`, `searchKibanaStackTraces`, `inspectDatadogApm`). When an incident enters `ProdOpsSupervisorAgent`, Java 21 Virtual Threads invoke all four MCP tools in parallel and synthesize a unified `TelemetryCorrelation` object.

---

### Q2: What are the different P1, P2, P3, and P4 severity-based production issues you have faced and handled?
* **Lead-Level Interview Answer:**
  > *"I classify severity strictly by **business impact, regulatory exposure, and workaround availability**:*
  > - **P1 (Critical — 15m Ack / 2h Mitigation / 4h Resolution):** *Complete outage of a revenue or regulatory workflow with no workaround. Example: Payment gateway or policy issuance API returning 500s across all channels, or claims payout batch failing on a statutory deadline.*
  > - **P2 (High — 30m Ack / 4h Resolution):** *Severe degradation of a major function where a manual or alternate workaround exists. Example: Underwriting quote engine taking 15+ seconds (causing intermittent timeouts) while broker portal fallback works, or nightly billing reconciliation delayed.*
  > - **P3 (Medium — 4h Ack / 24h Resolution):** *Localized functional defect affecting a single broker/account or non-critical reporting. Example: PDF endorsement document formatting glitch for one state variant.*
  > - **P4 (Low — 24h Ack / 5d Resolution):** *Cosmetic UI issue, minor log noise, or configuration/enhancement request with zero business disruption."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `SeverityAndSlaEngine.java` using a **hybrid deterministic + AI engine**. Hard business guardrails (e.g., `trafficImpacted > 25%`, `paymentOutage`, `regulatoryBreach`) deterministically enforce `P1_CRITICAL`, while Spring AI evaluates nuanced descriptions and calculates exact `ackDeadline`, `mitigationDeadline`, and `resolutionDeadline` timestamps.

---

### Q3: How do you assign 500+ monthly tickets based on priority to your team?
* **Lead-Level Interview Answer:**
  > *"Handling 500+ tickets a month (~25/day) requires eliminating cherry-picking and preventing engineer burnout. I run a **four-factor priority routing model**:*
  > 1. **SLA Urgency First:** *P1s immediately go to the Primary On-Call Lead + Domain SME; P2s are assigned within 15 minutes; P3/P4s are triaged in twice-daily batch windows.*
  > 2. **Domain Skill Affinity:** *Tickets are tagged by insurance module (`PolicyCore`, `Claims`, `Billing`, `Integrations`) and routed to engineers who own those services.*
  > 3. **Active Cognitive Load & Shift Awareness:** *I cap active P2 ownership at 2 tickets per engineer and respect follow-the-sun shift handoffs so tickets don't sit idle overnight.*
  > 4. **Symptom Clustering:** *During an incident storm, I link duplicate user tickets to a single Master Incident so one engineer fixes the root cause while L1 updates linked tickets in bulk."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `TeamRoutingAgent.java` + `EngineerRoster` entity. It scores available engineers by `domainSkillMatch`, `activeTicketLoad`, `shiftWindow`, and `tierCertification`, while `TriageAndClassificationAgent` deduplicates recurring error signatures into a parent incident.

---

### Q4: How does an issue move to the L3 category (L1 $\rightarrow$ L2 $\rightarrow$ L3 progression)?
* **Lead-Level Interview Answer:**
  > *"As a Lead, my biggest responsibility is protecting L3 core developers from noise while ensuring genuine code bugs reach them fast with zero 'ticket tennis.' Every issue follows a strict **three-tier gate**:*
  > - **L1 (Service Desk / Operations):** *Validates user access/data, checks Grafana service health, restarts stuck sessions, and applies documented SOP workarounds from the Known Error Database (KEDB). Resolves ~50–60% of volume.*
  > - **L2 (Production Application Support — My Team):** *Reproduces the issue in lower/prod-mirror environments, correlates Splunk/Kibana traces, inspects read-only DB state, checks recent config/feature-flag changes, and applies data/config patches. Resolves another ~30%.*
  > - **L3 (Core Engineering):** *An issue crosses to L3 **only** when L2 proves a code defect, race condition, memory leak, or schema bug. We never send a raw ticket; we hand over a **Verified L3 Escalation Packet** containing exact stack traces, failing build version, sanitized payload, and steps to reproduce."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `EscalationGatekeeperAgent.java`. The agent executes `verifyL1Checklist()` and `verifyL2Diagnostics()` against MCP telemetry and `pgvector` runbooks. Only if code-level root cause is confirmed does it emit `SupportTier.L3_CORE_ENGINEERING` along with a structured `EscalationDossier` record.

---

### Q5: Suppose you receive a complaint from a user right after a deployment—how do you handle the user and the issue?
* **Lead-Level Interview Answer:**
  > *"I manage post-deployment complaints on **two parallel tracks—Empathy & Transparency for the user, and Rapid Blast-Radius Containment for the system**:*
  > 1. **Immediate User Acknowledgement (Within 15 mins):** *I acknowledge the complaint directly, confirm we are actively investigating against the recent release, provide any immediate workaround, and commit to a specific next update time (e.g., 30 minutes)—never leaving the client guessing.*
  > 2. **Release Correlation & Before/After Delta:** *I check the deployment manifest for what changed (code, DB migration, config, or feature flag) and compare pre- vs. post-release error rates in Grafana.*
  > 3. **Fastest Safe Mitigation:** *If a feature flag can disable the broken path, we toggle it off in seconds. If error rates are climbing on core flows, I initiate a **controlled rollback** to the last known good artifact rather than debugging live in production, followed by a hotfix in lower environments."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `PostDeploymentTriageAgent.java`. It invokes `getRecentDeployments()` via MCP, calculates pre/post deployment metric deltas, recommends **Feature-Flag Kill Switch vs. Rollback vs. Hotfix**, drafts a tailored client response via `ClientCommsAgent`, and places both into `ApprovalGuardrailService` for Lead sign-off.

---

### Q6: If there are 2 P2 incidents at the same time, how do you handle both SLAs and in what approach?
* **Lead-Level Interview Answer:**
  > *"When two P2 incidents collide, treating them sequentially risks breaching the second SLA. I apply a **Triage-and-Divide SLA Burn-Rate Approach**:*
  > 1. **Assess SLA Burn Rate & Business Criticality:** *I compare remaining SLA time (`elapsed / total window`), financial deadlines (e.g., end-of-day billing cutoff vs. internal reporting), and whether one has a quick workaround.*
  > 2. **Split Ownership (Divide & Conquer):** *I assign two separate L2 engineers as dedicated Primary Owners—never making one engineer multitask both—while I act as the floating Lead removing blockers and reviewing fixes.*
  > 3. **Parallel Workaround vs. Root Fix:** *If P2-A has an immediate config/data workaround, we apply it in 20 minutes to stop the SLA clock, freeing capacity to swarm P2-B.*
  > 4. **Proactive Checkpoint Communication:** *I set automated reminders at **50% and 75% of each SLA window** to update stakeholders and trigger pre-breach escalation if either ticket exceeds 70% burn rate."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `ParallelSlaOrchestrator.java` (`POST /api/v1/incidents/parallel-p2`). It computes live `slaBurnRate`, ranks financial/regulatory criticality, assigns distinct primary/secondary engineers using optimistic locking, and schedules 50%/75% stakeholder update checkpoints.

---

### Q7: There is a P1 incident—how will you meet the deadline?
* **Lead-Level Interview Answer:**
  > *"In a P1, the golden rule is **Restore Service First, Investigate Deep RCA Later**. To beat the 2-hour mitigation / 4-hour resolution deadline, I immediately establish a **Structured Incident Command (War-Room)**:*
  > 1. **First 10 Minutes (Stabilize & Triage):** *Spin up the bridge, silence alert noise, confirm blast radius, and assign explicit roles: **Incident Commander (me)**, **Technical Lead**, and **Communications Lead**.*
  > 2. **Parallel Investigation Tracks:** *Instead of linear debugging, I split engineers into 3 parallel 15-minute time-boxed tracks: (a) Recent Deployments/Config changes, (b) Infrastructure/DB/Connection pools, and (c) Downstream Vendor APIs.*
  > 3. **Immediate Mitigation Lever:** *At the 30-minute mark, if no immediate fix is live, we pull the fastest safe lever—rollback, traffic reroute, pod scale-out, or circuit-breaker isolation.*
  > 4. **15-Minute Executive Cadence:** *The Comms Lead sends crisp updates every 15 minutes (Impact, Current Action, Next Checkpoint, ETA) so engineers aren't interrupted by status calls. Once service is green, we conduct a blameless 5-Whys RCA within 24 hours."*
* **How Implemented in `sentinel-prodops-agent`:**
  - Implemented in `P1WarRoomCommander.java` (`POST /api/v1/incidents/war-room`). It spawns parallel Virtual Thread diagnostic tracks, generates a prioritized mitigation checklist, drafts 15-minute executive stakeholder bulletins, and generates a structured **5-Whys Blameless RCA** report upon resolution.

---

## 7. Quickstart & Local Deployment

### Prerequisites
- **Java 21+** (`java -version`)
- **Docker & Docker Compose** (for PostgreSQL 17 + `pgvector`)
- **Anthropic API Key** (`ANTHROPIC_API_KEY`) or **OpenAI API Key** (`OPENAI_API_KEY`)

### 1. Start PostgreSQL 17 with `pgvector`
```bash
docker compose up -d
```

### 2. Configure Environment & Run Sentinel ProdOps Agent
```bash
export SPRING_PROFILES_ACTIVE=anthropic
export ANTHROPIC_API_KEY=sk-ant-your-key-here

./mvnw spring-boot:run
```

### 3. Access the War-Room Command Console & API Docs
- **War-Room Web UI:** `http://localhost:8080/index.html`
- **Swagger / OpenAPI UI:** `http://localhost:8080/swagger-ui.html`
- **Health & Metrics Actuator:** `http://localhost:8080/actuator/health`

### 4. Sample API Payloads to Test Key Scenarios
```bash
# 1. Trigger a P1 Critical Outage & War-Room Commander
curl -X POST http://localhost:8080/api/v1/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "ticketId": "INC-90412",
    "serviceName": "claims-payout-service",
    "domain": "Claims",
    "summary": "Commercial claims disbursement API returning HTTP 503 across all US regions",
    "description": "42% of automated claim payouts failing since 14:05 UTC with HikariPool connection timeout.",
    "reportedBy": "Chubb Claims Operations"
  }'

# 2. Simulate Parallel P2 SLA Contention
curl -X POST http://localhost:8080/api/v1/incidents/parallel-p2 \
  -H "Content-Type: application/json" \
  -d '[
    {"ticketId": "INC-90415", "serviceName": "billing-invoice-service", "domain": "Billing", "summary": "Month-end broker statement batch delayed 45 mins"},
    {"ticketId": "INC-90416", "serviceName": "policy-quote-engine", "domain": "PolicyCore", "summary": "Underwriting rating latency spiked to 12s p95"}
  ]'
```