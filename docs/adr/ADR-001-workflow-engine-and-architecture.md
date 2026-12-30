# ADR-001: Core Architecture & Workflow Engine Selection

- **Status**: Accepted (Updated 2026-12-30 — Modular Monolith Runtime Layout)
- **Date**: 2026-12-29 (Addendum: 2026-12-30)

## Update (2026-12-30): Modular Monolith + BFF Gateway
To keep the full 14-domain architecture comfortable on a **~12GB RAM** dev machine (and simplify IntelliJ debugging), the backend runtime was refactored from 15 separate Spring Boot JVMs into a **Modular Monolith with isolated PostgreSQL schemas**:
- **`backend/app/` (`shms-app`, port `8081`)**: single Spring MVC JVM composing all 14 pure-library domain modules under `backend/modules/<module>/` (no cross-module FKs or JPA joins).
- **`backend/gateway/` (`shms-gateway`, port `8080`)**: separate WebFlux BFF handling Dual-Realm Keycloak OIDC (`shms` and `shms-staff`), `HttpOnly` cookie session (`SHMS_SESSION`), live UserInfo revocation checks, and routing all `/api/v1/**` paths to `shms-app`.
- **Database**: single PostgreSQL database `shms_db` with **14 isolated schemas** (one per module, separate `flyway_schema_history` per schema via `ModularFlywayConfig` + `ModularSchemaMetadataContributor`). `keycloak_db` remains separate.
- **Future Extraction Path**: because module packages, REST paths, i18n bundles, Flyway folders (`db/migration/<module>/`), and PostgreSQL schemas remain strictly isolated, any module can be extracted back into a standalone microservice with minimal change.

## Context
SHMS must support reliable Event-Driven Microservices, distributed transactions, and dynamic outpatient clinical workflows while remaining runnable on a **local development machine with ~12GB RAM**.

## Decisions

### 1. Workflow Engine: Custom Persistent State Machine & Task Engine (`workflow-service`)
- **Considered**: Camunda 8 (Zeebe + Operate + Tasklist + Elasticsearch), Temporal, Custom Persistent State Machine.
- **Decision**: For MVP / local 12GB RAM development, implement a **Custom Persistent Workflow & Task Engine** inside `workflow-service` backed by PostgreSQL (`workflow_db`), using explicit state transitions, task dependency DAGs, timer/timeout scheduler jobs, retry/escalation handling, and a clean `WorkflowEnginePort` abstraction.
- **Rationale**:
  - Camunda 8 full stack (Zeebe + Elasticsearch/OpenSearch + Operate + Tasklist) consumes **4–6GB+ RAM** by itself, leaving insufficient memory for PostgreSQL, Kafka, Keycloak, Redis, MinIO, and Spring Boot services on a 12GB machine.
  - A custom engine uses **< 256MB JVM heap**, reuses PostgreSQL, gives full control over dynamic clinical parallel tasks & physical presence constraints, and avoids licensing complexity.
  - Trade-off: No built-in visual BPMN drag-and-drop designer in v1 (documented via Mermaid BPMN diagrams + DB-versioned workflow definitions).

### 2. Service Discovery: Docker Compose DNS (No Eureka / Config Server)
- In local/Docker environments, services discover each other via Docker DNS and environment variables (`.env`), keeping memory overhead low and architecture Kubernetes-ready.

### 3. Single Authoritative Capacity Owner
- `appointment-service` is the sole authority for `AppointmentSlot` and `SlotHold` capacity reservations using PostgreSQL atomic updates & constraints. `scheduling-service` owns working shifts and availability plans only.

### 4. Message Broker: Apache Kafka (KRaft Mode)
- No ZooKeeper container needed (saves RAM & simplifies startup). All services use Transactional Outbox/Inbox + Retry Topics + Dead Letter Topics (DLT).

### 5. Local Development Memory Budget (~12GB RAM)
- Use Docker Compose profiles (`core`, `booking`, `clinical`, `diagnostic`, `billing`, `pharmacy`, `hr`, `workflow`, `monitoring`, `full`).
- Keep monitoring stack (`prometheus`, `grafana`, `loki`, `tempo`) **off by default**.
- Limit Spring Boot JVM heap via `-Xms128m -Xmx256m` (or `384m` for gateway/heavy services) in local dev.
