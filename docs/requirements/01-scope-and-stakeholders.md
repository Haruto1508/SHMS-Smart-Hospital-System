# SHMS — Project Scope, Stakeholders & Domain Overview

## 1. Project Identity
- **Project Name**: Smart Hospital Management System (SHMS)
- **Architecture**: Event-Driven Microservices (Java 21 LTS, Spring Boot 3.5.x, Maven Multi-module Monorepo + React/TypeScript/Vite Frontend Monorepo)
- **Version 1 Scope**: Outpatient (khám ngoại trú) operations for a single hospital with multiple specialties, departments, and clinics, designed for clean future expansion.

---

## 2. Project Scope (In-Scope — v1 Outpatient)
1. **Public Website & CMS**: Hospital introduction, departments, doctors, reference service prices, news/FAQ, public schedules.
2. **Identity & Access Management**: Keycloak OAuth2/OIDC, RBAC, PBAC, Resource-level & Department-level Authorization, Service-to-Service auth.
3. **Patient Management**: Patient profile, identifiers, emergency contacts, guardians/authorized relatives, optional account linking, duplicate detection, identity verification.
4. **Organization & Catalog**: Hospital, departments, specialties, rooms, staff profiles/qualifications/licenses, medical equipment, service catalog & pricing.
5. **Workforce & Scheduling**: Shift templates, working shifts, staff assignment, doctor/room/equipment availability, capacity planning, conflict detection, emergency replacement.
6. **Appointment & Reception**: Slot holds, online booking, reschedule, cancel, walk-in registration (no account required), check-in (QR/Code/ID/manual), queue management & realtime queue display.
7. **Clinical Operations (EMR)**: Patient Visit, Encounter, vital signs, medical history/allergies, symptoms, preliminary & final diagnosis, clinical notes, service requests, treatment plan, signed prescriptions, follow-up requests, clinical discharge.
8. **Diagnostic Services (LIS & RIS)**: Lab sample collection/tracking/results, radiology orders/images/reports, result verification, amendments, repeat tests, equipment incidents.
9. **Workflow Orchestration**: Dynamic Patient Journey orchestration, sequential/parallel tasks, dependencies, authorized skip, retry, timeout, escalation, compensation.
10. **Billing & Payment**: Charge items, invoices, payment allocation (cash/transfer/mock gateway), refunds, cashier shifts & reconciliation.
11. **Pharmacy & Inventory**: Medication catalog, batch/expiry/recall tracking, stock reservation, partial/full dispensing, inventory movements & reconciliation.
12. **Notifications**: In-app, email, SMS/push adapters, appointment reminders, medication schedules/reminders, follow-up reminders.
13. **HR Operations**: Employment contracts, attendance, leave requests, overtime, salary structures, payroll calculation/approval, payslips, HR incidents.
14. **Reporting & Observability**: Operational/financial/HR/pharmacy read models & dashboards, Prometheus, Grafana, Loki, OpenTelemetry tracing, health checks.

## 3. Out of Scope (v1 — Future Expansion Ready)
- Multi-branch hospital federation (schema includes `hospital_id`/`branch_id` readiness only)
- Inpatient (nội trú) & bed management
- Emergency department (cấp cứu) full clinical module (only escalation/transfer handoff supported in v1)
- Surgery / Operating room management
- Health Insurance (BHYT) real-time claim integration
- Telemedicine / video consultation
- IoT / medical device direct hardware integration
- HL7 FHIR & DICOM/PACS server integration (architecture keeps clean adapter ports)

---

## 4. Stakeholders
| Stakeholder | Interest / Primary Goal |
|---|---|
| Hospital Board / Admin | Operational efficiency, revenue integrity, compliance, auditability, workforce utilization |
| Patients & Relatives | Easy booking, transparent wait times, accurate records, clear medication reminders & billing |
| Doctors & Nurses | Fast, safe EMR access, clear diagnostic status, zero unauthorized prescription changes |
| Lab / Radiology Staff | Clear specimen/image queues, safety verification, equipment incident escalation |
| Pharmacists | Accurate signed prescriptions, batch/expiry safety, zero negative inventory |
| Receptionists & Cashiers | Fast check-in/walk-in, accurate queue dispatch, error-free billing & shift closing |
| Staff Coordinators & HR | Conflict-free scheduling, rapid absence replacement, accurate payroll |
| IT / DevOps / Security | Local dev feasibility (12GB RAM), reliability, observability, zero PII leaks |

---

## 5. Actors (15 Roles)
`GUEST`, `PATIENT`, `RECEPTIONIST`, `DOCTOR`, `NURSE`, `LAB_TECHNICIAN`, `RADIOLOGY_TECHNICIAN`, `DIAGNOSTIC_REVIEWER`, `PHARMACIST`, `CASHIER`, `STAFF_COORDINATOR`, `HR_MANAGER`, `DEPARTMENT_MANAGER`, `ADMIN`, `SYSTEM`.

*(An account may hold multiple roles when properly authorized. `SYSTEM` uses a dedicated service identity, never an `ADMIN` account.)*

---

## 6. Business Domains (Bounded Contexts)
1. Identity & Access (`keycloak`)
2. Patient Management (`patient-service`)
3. Organization & Catalog (`organization-service`)
4. Human Resources (`hr-service`)
5. Workforce Scheduling & Capacity (`scheduling-service`)
6. Appointment Booking (`appointment-service`)
7. Reception & Queue (`reception-service`)
8. Clinical / EMR (`clinical-service`)
9. Diagnostics — LIS & RIS (`diagnostic-service`)
10. Workflow Orchestration (`workflow-service`)
11. Billing & Payment (`billing-service`)
12. Pharmacy & Inventory (`pharmacy-service`)
13. Notification & Reminders (`notification-service`)
14. Content Management (`cms-service`)
15. Reporting & Analytics (`reporting-service`)

---

## 7. Business Goals & Priority Order
1. **Business Logic & Rules Accuracy** (no CRUD shortcuts)
2. **Patient Journey Continuity** (online, walk-in, parallel diagnostics, exceptions)
3. **Data Integrity & Concurrency Safety** (no overbooking, no negative stock, no duplicate invoices/dispenses)
4. **Security & Privacy** (least privilege, no PII in QR codes/public displays/logs)
5. **Distributed Transaction Resilience** (Outbox/Inbox, Saga, idempotency, compensation)
6. **Maintainability & Local Usability** (Docker Compose profiles, ~12GB RAM target)

---

## 8. Assumptions (Development Baseline)
| ID | Assumption | Notes |
|---|---|---|
| ASM-01 | Single hospital outpatient facility in v1 | `branch_id` reserved for future multi-branch |
| ASM-02 | External SMS/Push/Payment gateways use mock adapters in local dev | Ports designed for drop-in real providers |
| ASM-03 | `diagnostic-service` combines LIS & RIS in v1 | Can split into two services later if load demands |
| ASM-04 | `HR_MANAGER` permissions exist separately even if demo assigns them alongside `ADMIN` | Enforces separation of concerns |
| ASM-05 | Policy values (e.g., 5-min hold, 15-min late grace) are configurable seeds, not real hospital law | Stored with `effective_date` and `policy_version` |
| ASM-06 | Local dev machine has ~12GB RAM | Docker Compose profiles + JVM heap limits required |
| ASM-07 | Patient profiles can exist without Keycloak accounts | Supports walk-in patients seamlessly |
| ASM-08 | Currency precision uses `NUMERIC(19, 4)` / `BigDecimal` (never `float`/`double`) | Default currency: VND (configurable) |

---

## 9. Open Questions (To Confirm Before Production / Later Phases)
| ID | Question | Impact | Proposed Default for Dev |
|---|---|---|---|
| OQ-01 | Which diagnostic/consultation services strictly require prepayment vs post-payment? | Workflow & Billing guards | Configurable `payment_policy` per service (`PREPAY`, `POSTPAY`, `EXEMPT`) |
| OQ-02 | Exact retention period for medical records and audit logs? | Compliance / Storage | Soft-delete/amendment only; no hard deletes on confirmed clinical/financial records |
| OQ-03 | Online payment provider selection (VNPay, MoMo, Stripe, bank QR)? | `billing-service` adapter | Mock payment adapter with `SUCCESS`/`FAILED`/`UNKNOWN` simulation |
| OQ-04 | Should patients see preliminary/unverified lab results? | Privacy & clinical safety | Only `RELEASED` (verified) results visible to `PATIENT` |
| OQ-05 | Partial dispensing policy when remaining stock arrives later? | Pharmacy & Billing | Create partial `DispenseRecord`, adjust/refund unfulfilled items, allow doctor revision |
| OQ-06 | Exact approval hierarchy for HR Payroll and Refunds? | Authorization | Refund > threshold requires `ADMIN` or `DEPARTMENT_MANAGER`; Payroll requires `ADMIN` approval |
