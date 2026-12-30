# SHMS — Bounded Contexts, Module Boundaries & Dependency Graph

> **Runtime Note (Updated 2026-12-30)**: The 14 bounded contexts below are implemented as isolated pure-library Maven modules under `backend/modules/<module>/`, composed inside a single **Modular Monolith** runner (`backend/app`, port `8081`) behind `backend/gateway` (`shms-gateway`, port `8080`). Each module owns a dedicated PostgreSQL schema (`shms_db.<module>`) with its own `flyway_schema_history` and no cross-schema foreign keys or JPA joins. `keycloak_db` remains a separate database.

## 1. Context Map & Module Dependency Graph

```mermaid
flowchart LR
    GW["gateway (shms-gateway)"] --> KC["Keycloak (OIDC)"]
    GW --> APP["app (shms-app:8081)"]
    APP --> PAT["modules/patient"]
    APP --> ORG["modules/organization"]
    APP --> HR["modules/hr"]
    APP --> SCH["modules/scheduling"]
    APP --> APT["modules/appointment"]
    APP --> REC["modules/reception"]
    APP --> CLN["modules/clinical"]
    APP --> DIA["modules/diagnostic"]
    APP --> WF["modules/workflow"]
    APP --> BIL["modules/billing"]
    APP --> PHR["modules/pharmacy"]
    APP --> NOT["modules/notification"]
    APP --> CMS["modules/cms"]
    APP --> REP["modules/reporting"]

    APT -. "Query availability / reserve slot" .-> SCH
    APT ==> |"Kafka: Appointment events"| WF
    APT ==> |"Kafka: Appointment events"| NOT
    REC ==> |"Kafka: CheckInCompleted / WalkInRegistered"| WF
    REC ==> |"Kafka: Queue events"| NOT
    CLN ==> |"Kafka: DiagnosticRequested"| DIA
    CLN ==> |"Kafka: PrescriptionSigned"| PHR
    CLN ==> |"Kafka: Clinical events"| WF
    CLN ==> |"Kafka: Chargeable events"| BIL
    DIA ==> |"Kafka: Diagnostic events"| WF
    DIA ==> |"Kafka: ResultReleased"| CLN
    DIA ==> |"Kafka: ResultReleased"| NOT
    PHR ==> |"Kafka: StockReserved / Chargeable"| BIL
    PHR ==> |"Kafka: MedicineDispensed"| WF
    PHR ==> |"Kafka: MedicineDispensed"| NOT
    BIL ==> |"Kafka: PaymentSucceeded / Refunded"| WF
    BIL ==> |"Kafka: PaymentSucceeded"| DIA
    BIL ==> |"Kafka: PaymentSucceeded"| PHR
    WF ==> |"Kafka: Task/Journey events"| REC
    WF ==> |"Kafka: Escalation events"| NOT
    HR -. "Approved leave updates" .-> SCH
    REP -. "Read-model events" .-> REP
```
*(Solid/double arrows `==>` = asynchronous Kafka events via Transactional Outbox; dashed arrows `-.->` = lightweight synchronous queries or read projections.)*

## 2. Module Responsibility & Data Ownership Matrix

| Module (`backend/...`) | PostgreSQL Schema | Exclusive Authoritative Data | Must NOT Own |
|---|---|---|---|
| `gateway` (`shms-gateway`) | None (stateless) | Dual-Realm OIDC BFF session (`SHMS_SESSION`), routing, CORS, correlation ID | Business logic, DB queries |
| `keycloak` | `keycloak_db` (separate DB) | Credentials, roles, tokens, sessions, service accounts | Full patient/staff profiles, EMR |
| `modules/patient` | `shms_db.patient` | Patient profile, identifiers, guardians, duplicates, account link | Medical records, appointments |
| `modules/organization` | `shms_db.organization` | Hospital, branch, dept, specialty, room, staff profile, license, equipment, service catalog/price, cross-dept incidents | Shifts, payroll, clinical records |
| `modules/hr` | `shms_db.hr` | Contracts, attendance, leave, overtime, salary, payroll, payslips, HR incidents | Shift assignments, appointment slots |
| `modules/scheduling` | `shms_db.scheduling` | Shift templates, working shifts, staff assignments, doctor/room/equipment availability, walk-in/online capacity plan | Confirmed appointment records |
| `modules/appointment` | `shms_db.appointment` | **Single authority for booking slots**: `AppointmentSlot`, `SlotHold`, `Appointment`, waiting list, no-show, reschedule | PatientVisit, QueueTicket |
| `modules/reception` | `shms_db.reception` | Check-in records, walk-in intake, `QueueTicket`, queue counters, missed/recall/transfer | Encounter, diagnosis, medical records |
| `modules/clinical` | `shms_db.clinical` | **Authoritative clinical record**: `PatientVisit`, `Encounter`, vitals, medical record, diagnosis, `ServiceRequest`, `Prescription`, discharge | Lab specimens, invoices, stock |
| `modules/diagnostic` | `shms_db.diagnostic` | `DiagnosticOrder`, `Specimen`, lab results, radiology orders/images/reports, verification/amendments | Prescriptions, payments |
| `modules/workflow` | `shms_db.workflow` | `WorkflowInstance`, `WorkflowTask`, dependencies, Saga state, retries, escalations, workflow incidents | Clinical diagnosis, billing math, stock |
| `modules/billing` | `shms_db.billing` | `ChargeItem`, `Invoice`, `Payment`, `PaymentAllocation`, `Refund`, cashier shifts, reconciliation | Prescriptions, clinical status |
| `modules/pharmacy` | `shms_db.pharmacy` | Medication catalog, batches, inventory, movements, `StockReservation`, `DispenseRecord` | Diagnosis, prescription authoring |
| `modules/notification` | `shms_db.notification` | Templates, preferences, delivery logs, reminders (appt/med/follow-up) | Source domain state |
| `modules/cms` | `shms_db.cms` | Public banners, news, announcements, FAQs, public doctor/service pages | Internal clinical/HR data |
| `modules/reporting` | `shms_db.reporting` | Materialized read models & dashboards from events | Write authority over operational data |

## 3. Critical Boundary Resolutions (Avoiding Distributed Monolith)
1. **Scheduling vs Appointment**: `scheduling-service` manages **who works when/where** (shifts, assignments, leaves, base capacity). `appointment-service` is the **single authoritative owner** of bookable `AppointmentSlot` and `SlotHold` capacity reservations so the two services never race to decrement the same capacity.
2. **Reception vs Clinical**: `reception-service` handles check-in, walk-in intake, and queue tickets. `clinical-service` owns the authoritative `PatientVisit`, `Encounter`, vitals, and diagnosis.
3. **Clinical vs Diagnostic**: `clinical-service` owns the doctor's intent (`ServiceRequest`). `diagnostic-service` owns execution (`DiagnosticOrder`, `Specimen`, images, verification).
4. **Clinical vs Pharmacy**: `clinical-service` owns the authored & signed `Prescription`. `pharmacy-service` owns inventory, batch reservation, and `DispenseRecord` (never modifies the prescription).
5. **Billing vs Pharmacy**: `pharmacy-service` emits chargeable item data when reserving/adjusting stock. `billing-service` owns `Invoice`, `Payment`, and `Refund`.
6. **Workflow vs Business Services**: `workflow-service` orchestrates tasks and dependencies but **never** replaces business invariants inside domain services.
7. **Organization vs HR**: `organization-service` owns operational master data (staff profile, license, room, dept). `hr-service` owns employment lifecycle (contract, attendance, leave, payroll).
8. **Notification vs Patient Portal**: `notification-service` owns reminder schedules and delivery adapters; Patient Portal fetches domain data directly through `api-gateway` and receives realtime push updates via SSE/WebSocket.
