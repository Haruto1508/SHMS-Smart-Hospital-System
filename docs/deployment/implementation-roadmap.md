# SHMS — Implementation Roadmap & Local 12GB RAM Strategy

> **Current Layout (Updated 2026-12-30)**: Backend now runs as a **Modular Monolith** with only **2 JVMs**: `backend/gateway` (`shms-gateway`, `8080`) + `backend/app` (`shms-app`, `8081`, composing 14 isolated library modules under `backend/modules/*` over `shms_db` with 14 schemas). See [Local Run Guide](local-run-and-troubleshooting.md).

## 1. Local Development Profile Strategy (~12GB RAM Target)
To run smoothly on a ~12GB RAM machine, **never start all services + full observability simultaneously**.

| Docker Compose Profile | Included Components | Est. RAM |
|---|---|---|
| `core` | PostgreSQL (multi-DB), Kafka (KRaft), Redis, Keycloak, MinIO, `api-gateway` | ~2.8–3.5 GB |
| `booking` | `core` + `patient-service`, `organization-service`, `scheduling-service`, `appointment-service`, `reception-service` | +~1.5 GB |
| `clinical` | `core` + `clinical-service`, `workflow-service`, `notification-service` | +~1.0 GB |
| `diagnostic` | `core` + `diagnostic-service` | +~0.35 GB |
| `billing` | `core` + `billing-service`, `pharmacy-service` | +~0.7 GB |
| `hr` | `core` + `hr-service`, `cms-service`, `reporting-service` | +~0.9 GB |
| `monitoring` *(opt-in)* | Prometheus, Grafana, Loki, Tempo/Jaeger | ~1.5–2.0 GB |

- **JVM Heap Limits (local dev)**: `-Xms128m -Xmx256m` per standard microservice; `-Xms192m -Xmx384m` for `api-gateway`.
- **Hybrid Dev Mode**: Run `core` infrastructure in Docker and run only the active Spring Boot service(s) in IDE + active frontend app with Vite (`npm`/`pnpm`).

## 2. Phase-by-Phase Roadmap

| Phase | Scope | Key Deliverables |
|---|---|---|
| **Phase 0** *(Done)* | Business Analysis & Architecture | Scope, RBAC Matrix, Use Cases, Journey, Rules, BPMN, Bounded Contexts, State Machines, Sagas, ADR-001, ERDs, API & Event Contracts, Sitemap |
| **Phase 1** | Architecture & Foundation | Root Monorepo (`backend/`, `frontend/`, `infrastructure/`), Maven parent POM + shared libs (`common-core`, `event-contracts`, `observability`, `test-support`), `api-gateway`, Docker Compose (`core`), PostgreSQL init script, Keycloak realm, Kafka KRaft, Redis, MinIO, `.env.example`, Outbox/Inbox base |
| **Phase 2** | Patient, Organization & Scheduling | `patient-service`, `organization-service`, `scheduling-service` + Flyway migrations, seed data, tests |
| **Phase 3** | Appointment & Reception | `appointment-service` (SlotHold + atomic booking + idempotency + jobs), `reception-service` (check-in, walk-in, queue + SSE) |
| **Phase 4** | Core Patient Journey | `workflow-service` (custom persistent engine), `clinical-service` (Visit, Encounter, vitals, diagnosis, prescriptions) |
| **Phase 5** | Diagnostic Workflow | `diagnostic-service` (LIS/RIS, specimens, MinIO images, verification/amendments) |
| **Phase 6** | Billing & Pharmacy | `billing-service` (ChargeItem, Invoice, Payment, Refund, shift closing), `pharmacy-service` (batches, reservations, dispensing), `notification-service` |
| **Phase 7** | Patient Portal | `frontend/shared-ui`, `frontend/api-client`, `frontend/patient-portal`, `frontend/queue-display` |
| **Phase 8** | Staff & Admin Portal | `frontend/staff-portal`, `frontend/admin-portal`, `hr-service`, `cms-service` |
| **Phase 9** | Reporting & Observability | `reporting-service`, Prometheus, Grafana, Loki, OpenTelemetry tracing dashboards |
| **Phase 10** | Quality Assurance | Full Unit, Integration (Testcontainers), Contract, Concurrency, Security, E2E (Playwright), Failure Recovery & Deployment Guide |

## 3. Verification Gate After Every Phase
Before moving to the next phase:
- Build passes cleanly (`mvn` / `npm`).
- Flyway migrations apply cleanly on fresh DB.
- Tests pass (unit + integration where applicable).
- Acceptance criteria & security invariants checked.
- Documentation / ADRs updated if decisions change.
