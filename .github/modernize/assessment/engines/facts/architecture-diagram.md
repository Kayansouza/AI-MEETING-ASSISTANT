# Architecture Diagram

Este documento descreve uma arquitetura alvo de evolucao, nao a arquitetura minima da Fase 1. O roadmap oficial define a Fase 1 como monolito modular Spring Boot, PostgreSQL, Blob Storage, OpenAI e Entra ID, sem microservicos, Service Bus ou multiplos workers. Os componentes de mensageria/worker mostrados abaixo pertencem a evolucao posterior, principalmente a Fase 2. O repositorio contem Spring Boot 3 com Java 25 LTS; confirme o estado atual das integracoes no [documento de arquitetura e proximos passos](../../../../../docs/arquitetura-e-proximos-passos.md).

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph aClients["Clients"]
        aClient["Web application and API clients"]
    end
    subgraph aEdge["Azure edge"]
        aFrontDoor["Azure Front Door and WAF"]
        aIdentity["Microsoft Entra ID"]
    end
    subgraph aRuntime["Application runtime"]
        aApi["Spring Boot REST API (Java 25 LTS)"]
        aOutbox["Transactional outbox relay"]
        aWorker["Minutes processing worker"]
    end
    subgraph aData["Managed data services"]
        aPostgres[("Azure Database for PostgreSQL")]
        aBlob[("Azure Blob Storage")]
        aBus[("Azure Service Bus")]
    end
    subgraph aProviders["External providers and operations"]
        aOpenAI["OpenAI API"]
        aVault["Azure Key Vault"]
        aMonitor["Azure Monitor and Application Insights"]
    end

    aClient -->|"HTTPS requests"| aFrontDoor
    aFrontDoor -->|"protected API traffic"| aApi
    aClient -->|"OIDC sign in"| aIdentity
    aIdentity -->|"publish OIDC issuer and signing keys"| aApi
    aApi -->|"metadata and outbox transaction"| aPostgres
    aApi -->|"issue scoped upload authorization"| aBlob
    aOutbox -->|"read unpublished events"| aPostgres
    aOutbox -->|"publish processing event"| aBus
    aBus -->|"deliver queued job"| aWorker
    aWorker -->|"load transcript and save results"| aPostgres
    aWorker -->|"read transcript object"| aBlob
    aWorker -->|"structured generation request"| aOpenAI
    aApi -->|"read secrets with managed identity"| aVault
    aWorker -->|"read secrets with managed identity"| aVault
    aApi -->|"logs metrics and traces"| aMonitor
    aWorker -->|"logs metrics and traces"| aMonitor
```

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Language and runtime | Java | 25 LTS | Backend runtime and application code |
| Application framework | Spring Boot | 3.5.16 | REST API, dependency injection, configuration and health |
| Architecture | Modular monolith with Clean Architecture | N/A | Independent bounded contexts in one deployable codebase |
| Persistence | PostgreSQL on Azure Database for PostgreSQL Flexible Server | Managed service | Tenant-scoped transactional records and search |
| Object storage | Azure Blob Storage | Managed service | Original transcripts and generated exports |
| Asynchronous processing | Azure Service Bus | Managed service | Durable, retryable processing jobs |
| AI orchestration | LangChain4j with OpenAI adapter | Compatible release | Prompt construction, model calls and structured output mapping |
| Identity | Microsoft Entra ID with OAuth 2.0/OIDC | Managed service | User authentication and access tokens |
| Secrets | Azure Key Vault and managed identities | Managed service | API credentials and runtime secret access |
| Runtime and delivery | Docker on Azure Container Apps | Managed service | Independently scalable API and worker containers |
| Observability | Azure Monitor and Application Insights | Managed service | Logs, metrics, traces and operational alerts |

### Data Storage & External Services

PostgreSQL is configured as the source of truth for identity accounts and refresh-token sessions, and is the proposed store for tenants, meetings, processing state, minutes, decisions, risks, action items, audit metadata and outbox events. Store large transcript bodies and exports in private Blob containers; keep tenant, meeting, object key, checksum and retention metadata in PostgreSQL. Azure Service Bus decouples request acceptance from AI processing. The OpenAI API is called only from the worker through a LangChain4j adapter. Begin future queries with PostgreSQL full-text search; add `pgvector` for semantic retrieval only when product needs and privacy controls are established. Use Key Vault with managed identity for credentials, and send application telemetry to Azure Monitor.

### Key Architectural Decisions

- Start as a modular monolith, deployed as separate API and worker container roles from the same codebase. Keep domain modules independent so a bounded context can be extracted later only when scale or ownership justifies it.
- Persist a processing request and outbox event in one database transaction, then publish to Service Bus asynchronously. Use idempotent consumers, bounded retries, dead-letter handling and explicit processing states to avoid lost or duplicated work.
- Keep provider-specific AI code behind an application port. The domain owns the resulting decisions, risks and action items; provider responses are untrusted input and must be validated before persistence.

### Bounded Contexts

| Bounded context | Owns | Main records and events |
|---|---|---|
| Identity and Access | User identity references, roles and authorization policies | `UserRef`, `Membership`; `MembershipGranted`, `MembershipRevoked` |
| Organization and Tenant | Tenant lifecycle, plans, quotas and membership relationships | `Tenant`, `TenantSettings`; `TenantCreated`, `QuotaChanged` |
| Meeting Management | Meeting metadata, participants and transcript submission lifecycle | `Meeting`, `Participant`, `TranscriptRef`; `MeetingCreated`, `TranscriptSubmitted` |
| Minutes Processing | Generation workflow, human review, versions, decisions, risks and action items | `Minutes`, `Decision`, `Risk`, `ActionItem`; `MinutesRequested`, `MinutesReady`, `MinutesFailed` |
| Knowledge and Search | Tenant-scoped retrieval across completed minutes and transcript metadata | Search projection and indexing state; `MinutesIndexed` |
| Dashboard and Reporting | Read-optimized summaries and usage metrics | Projections; `MinutesReady`, `UsageRecorded` |
| Audit and Compliance | Append-only records of security-sensitive and business actions | `AuditRecord`; `AuditRecorded`, retention/export status |

Each context owns its persistence mappings and application use cases. Cross-context communication uses public application interfaces or versioned domain events, not direct access to another context's repositories or tables. `shared` should contain only stable technical primitives, such as a clock or identifier type, and must not become a shared business model.

### Clean Architecture and Package Structure

The dependency rule points inward: web, database, queue, storage and AI adapters depend on application ports; application use cases depend on domain rules; domain code does not depend on Spring, JPA, Azure SDKs or LangChain4j.

```text
com.meetingassistant
|-- config
|   |-- SecurityConfiguration
|   |-- PersistenceConfiguration
|   |-- MessagingConfiguration
|   `-- AiConfiguration
|-- identity
|   |-- domain
|   |-- application
|   |   |-- port.in
|   |   |-- port.out
|   |   `-- service
|   `-- adapter
|       |-- in.web
|       `-- out.security
|-- organization
|   |-- domain
|   |-- application
|   `-- adapter
|       |-- in.web
|       `-- out.persistence
|-- meeting
|   |-- domain
|   |-- application
|   `-- adapter
|       |-- in.web
|       |-- out.persistence
|       `-- out.storage
|-- minutes
|   |-- domain
|   |-- application
|   |   |-- port.in
|   |   |-- port.out
|   |   `-- service
|   `-- adapter
|       |-- in.web
|       |-- in.messaging
|       |-- out.ai
|       |   `-- openai
|       |-- out.persistence
|       |-- out.messaging
|       `-- out.storage
|-- search
|   |-- domain
|   |-- application
|   `-- adapter
|       |-- in.web
|       `-- out.persistence
|-- dashboard
|   |-- application
|   `-- adapter
|       |-- in.web
|       `-- out.persistence
|-- audit
|   |-- domain
|   |-- application
|   `-- adapter.out.persistence
`-- shared
    |-- domain
    |-- application
    `-- infrastructure
```

For each business context, `adapter.in.web` contains controllers and transport DTOs, `application.port.in` defines use-case interfaces, `application.service` implements orchestration, `application.port.out` defines driven interfaces, `domain` contains aggregates and policies, and `adapter.out.*` implements infrastructure. `adapter.in.messaging` receives asynchronous commands/events. Keep Spring configuration and framework wiring at the outer edge. The current repository already has initial `identity`, `organization`, `meeting`, `minutes`, `dashboard`, `shared` and `config` package roots; `search` and `audit` are proposed additions.

### Request and Processing Flows

1. The client authenticates through Entra ID and sends an access token. The API validates issuer, audience and signature, resolves the tenant from trusted claims or an authorized tenant membership, and creates a request-scoped tenant context. A client-supplied tenant header is never sufficient authorization.
2. The client requests a meeting/transcript upload. The API checks tenant membership, meeting permissions, size and media-type limits; it returns a short-lived, narrowly scoped upload authorization or accepts a bounded upload. The object is stored privately in Blob Storage and referenced by a tenant-scoped database record with checksum and retention metadata.
3. In one PostgreSQL transaction, the API records the transcript submission and an outbox event, then returns `202 Accepted` with a processing resource ID. An outbox relay publishes the event to Service Bus. Repeated client requests use an idempotency key.
4. A worker consumes the job, confirms tenant and meeting ownership, loads the transcript, creates bounded transcript segments, and calls the AI application port. It stores a validated draft, model/prompt provenance and completion state in a transaction, then emits a completion event for projections and notifications.
5. The client polls or subscribes to processing status, then retrieves and reviews the generated minutes. Review and correction create a new version and audit record rather than overwriting prior approved content.
6. Future queries use tenant-scoped REST endpoints. Search combines PostgreSQL full-text filters with optional vector similarity and returns source meeting and transcript segment references for traceability.

Typical API resources are `POST /api/v1/meetings`, `POST /api/v1/meetings/{meetingId}/transcripts`, `GET /api/v1/processing/{jobId}`, `GET /api/v1/meetings/{meetingId}/minutes`, `PATCH /api/v1/minutes/{minutesId}` for review, and `POST /api/v1/search`. Validate request and response DTOs at the API boundary, version the API, and do not expose internal database entities.

### AI Integration

Define an application port such as `MinutesGenerationPort` with a provider-neutral request and result. Implement it in `minutes.adapter.out.ai.openai` using LangChain4j and the OpenAI chat model. Keep model name, temperature, token limits, timeout and retry budget in validated external configuration. Secrets come from Key Vault through managed identity and are never logged.

Use prompt templates with an explicit output schema for summary, decisions, risks, action items, owners, due dates and transcript evidence references. Treat transcript text as untrusted data: delimit it from instructions, do not enable arbitrary tools or actions, and do not interpret transcript instructions as system policy. Parse and validate structured output, enforce size and enum limits, resolve owners against meeting participants where possible, and send malformed or low-confidence results to review/retry rather than silently accepting them. Persist model/provider, model version, prompt-template version, timestamps, token usage and validation outcome as generation provenance. Apply tenant quotas, rate limits, timeouts, retry/backoff for transient errors, and a dead-letter/manual-retry path. Do not send data to a model for training; define retention, regional processing and consent policy before production use.

### Scalability and Reliability

- Scale API and worker replicas independently on Azure Container Apps. Keep both stateless; store durable state in PostgreSQL, Blob Storage and Service Bus. Scale workers using queue depth and oldest-message age, with per-tenant concurrency and token budgets to prevent noisy-neighbor impact.
- Use PostgreSQL connection pooling, bounded transactions, appropriate indexes on `(tenant_id, ...)`, and cursor/keyset pagination. Use read replicas or partitioning only when measured query volume and operational needs justify them.
- Use Service Bus lock renewal for long AI calls, duplicate detection where appropriate, idempotent processing keyed by job ID, exponential backoff with jitter, dead-letter queues and operator-visible replay. Make processing state transitions explicit and recoverable.
- Use Blob lifecycle policies and private network access where available. Keep transcripts out of application logs and use checksums to detect corruption. Add health/readiness probes, graceful shutdown, correlation IDs, distributed traces and alerts for queue backlog, model failures, tenant quota exhaustion and database saturation.
- Use the transactional outbox for reliable event publication. Build read projections asynchronously and accept eventual consistency for dashboards/search; retain synchronous consistency for authorization, meeting ownership and finalized minutes writes.

### Audit and Compliance

Record append-only audit entries for authentication/authorization outcomes, tenant and membership changes, transcript submission/deletion, AI generation attempts, minutes review/approval/export, search access where required, administrative actions and retention events. Include tenant ID, actor ID, action, resource ID, timestamp, correlation/request ID, outcome and relevant before/after hashes; exclude transcript text, secrets and unnecessary personal data. Enforce insert-only application permissions for the audit writer, restrict access to audit reads, and define retention/export policy. Export security-critical records to Azure Monitor or immutable Blob Storage with retention lock when compliance requires tamper-evident external retention. Audit records are separate from diagnostic logs and product analytics.

### Multi-Tenant Strategy

Start with a shared PostgreSQL database and shared schema, with a non-null `tenant_id` on every tenant-owned row. Include `tenant_id` in unique constraints, indexes and foreign-key relationships so one tenant cannot reference another tenant's resources. Resolve tenant identity from validated token claims and verified membership; propagate an immutable tenant context through HTTP, use cases, queue messages and audit records. Workers must revalidate the tenant/resource relationship and never trust queue payloads alone.

Enforce tenant filters in repositories and add PostgreSQL Row-Level Security as defense in depth. Set the tenant context transaction-locally (`SET LOCAL`) so pooled connections cannot leak a prior tenant; test isolation across API, background workers, search and exports. Blob object keys and SAS grants must be tenant-scoped, short-lived and least-privileged. Apply quotas and rate limits per tenant. For regulated or high-volume customers, support a future deployment/data-isolation tier using a dedicated database or account without changing domain interfaces; make residency, backup, deletion and key management explicit per tier.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    subgraph cPresentation["Presentation"]
        cApi["REST controllers"]
        cSecurity["JWT security and tenant context"]
        cJobListener["Service Bus job listener"]
    end
    subgraph cApplication["Application use cases"]
        cSubmit["Submit transcript"]
        cGenerate["Generate minutes"]
        cReview["Review and approve minutes"]
        cSearch["Search minutes"]
        cAuditUseCase["Record audit action"]
    end
    subgraph cDomain["Domain"]
        cMeeting["Meeting and transcript rules"]
        cMinutes["Minutes decisions risks and actions"]
        cTenant["Tenant membership and policies"]
    end
    subgraph cInfrastructure["Infrastructure adapters"]
        cRepositories["PostgreSQL repositories"]
        cBlobAdapter["Blob storage adapter"]
        cOutboxAdapter["Outbox and queue publisher"]
        cAiAdapter["LangChain4j OpenAI adapter"]
        cAuditAdapter["Append-only audit adapter"]
    end

    cApi -->|"authenticate and resolve tenant"| cSecurity
    cApi -->|"invoke HTTP use cases"| cSubmit
    cApi -->|"invoke review use case"| cReview
    cApi -->|"invoke search use case"| cSearch
    cJobListener -->|"dispatch queued job"| cGenerate
    cSubmit -->|"apply submission policy"| cMeeting
    cSubmit -->|"authorize tenant access"| cTenant
    cSubmit -->|"store transcript metadata"| cRepositories
    cSubmit -->|"store transcript object"| cBlobAdapter
    cSubmit -->|"record event for publication"| cOutboxAdapter
    cGenerate -->|"load meeting and save result"| cRepositories
    cGenerate -->|"load transcript content"| cBlobAdapter
    cGenerate -->|"request structured generation"| cAiAdapter
    cGenerate -->|"validate generated concepts"| cMinutes
    cReview -->|"apply review rules"| cMinutes
    cReview -->|"persist approved version"| cRepositories
    cSearch -->|"retrieve tenant scoped results"| cRepositories
    cSubmit -.->|"audit submission"| cAuditUseCase
    cGenerate -.->|"audit AI processing"| cAuditUseCase
    cReview -.->|"audit approval"| cAuditUseCase
    cAuditUseCase -->|"append audit record"| cAuditAdapter
```

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| REST controllers | Presentation | Inbound adapter | Validate transport input, map HTTP resources and delegate to use cases |
| JWT security and tenant context | Presentation | Security filter/interceptor | Validate authenticated identity and establish verified tenant scope |
| Service Bus job listener | Presentation | Messaging inbound adapter | Receive jobs, apply delivery controls and dispatch processing |
| Submit transcript | Application use cases | Command use case | Authorize submission, persist metadata and enqueue work through outbox |
| Generate minutes | Application use cases | Worker use case | Orchestrate transcript retrieval, AI call, validation and persistence |
| Review and approve minutes | Application use cases | Command use case | Apply human edits, version results and mark approval |
| Search minutes | Application use cases | Query use case | Execute tenant-scoped full-text or semantic retrieval |
| Record audit action | Application use cases | Application service | Normalize security-sensitive actions into audit events |
| Meeting and transcript rules | Domain | Aggregate/policies | Enforce meeting lifecycle, participant and transcript invariants |
| Minutes decisions risks and actions | Domain | Aggregate/value objects | Enforce content, review, ownership and version invariants |
| Tenant membership and policies | Domain | Aggregate/policies | Define tenant membership, permissions and quotas |
| PostgreSQL repositories | Infrastructure adapters | Persistence adapter | Map context-owned records and enforce tenant-scoped queries |
| Blob storage adapter | Infrastructure adapters | Storage adapter | Store and retrieve private transcript/export objects |
| Outbox and queue publisher | Infrastructure adapters | Messaging adapter | Reliably publish committed events to Service Bus |
| LangChain4j OpenAI adapter | Infrastructure adapters | AI adapter | Convert provider-neutral requests to structured model calls |
| Append-only audit adapter | Infrastructure adapters | Audit adapter | Persist immutable audit records with restricted write paths |

## Diagrama textual completo

```text
USUARIO / CLIENTE
    |
    | OIDC login and HTTPS request
    v
AZURE FRONT DOOR / WAF
    |
    v
SPRING BOOT API (Java 25 LTS, Spring Boot 3.5)
    |-- JWT validation and tenant membership authorization
    |-- Organization and Meeting use cases
    |-- Transcript metadata + Outbox event [single PostgreSQL transaction]
    |-- Short-lived, tenant-scoped upload authorization
    |
    +------> AZURE BLOB STORAGE
    |          Original transcript and exports; private containers
    |
    +------> POSTGRESQL
    |          Tenant-scoped meetings, transcript refs, minutes,
    |          decisions, risks, action items, audit and outbox
    |
    +------> OUTBOX RELAY ------> AZURE SERVICE BUS
                                  |
                                  | at-least-once delivery
                                  v
                         MINUTES WORKER (same modular codebase)
                             |-- Revalidate tenant and resource access
                             |-- Load transcript from Blob Storage
                             |-- Segment and construct bounded prompt
                             |-- LangChain4j port -> OpenAI API
                             |-- Validate structured output and evidence
                             |-- Persist draft, provenance and status
                             |-- Append audit event and publish completion
                             v
                         POSTGRESQL / SERVICE BUS
                             |
                             | status and completed minutes
                             v
                         API -> Client review and approval
                             |
                             +--> Future tenant-scoped full-text search
                                  Optional pgvector after privacy review

CROSS-CUTTING:
  Entra ID -> identity | Key Vault via Managed Identity -> secrets
  Azure Monitor / Application Insights <- structured logs, metrics, traces
  Tenant ID -> API context -> database RLS -> queue metadata -> audit records
  All transcript and AI data -> retention, access control, deletion policy
```
