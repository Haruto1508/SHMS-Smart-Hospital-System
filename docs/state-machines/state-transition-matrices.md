# SHMS — Core Domain Model & State Transition Matrices

> **Rule**: No API may expose generic `PATCH /{id}/status`. All transitions go through explicit command endpoints with guard checks, role authorization, optimistic locking (`version`), and Outbox event emission.

## 1. Appointment (`appointment-service`)
| Current State | Trigger / Command | Target State | Actor | Guard / Business Rule | Event Emitted |
|---|---|---|---|---|---|
| `PENDING` | `confirm` | `CONFIRMED` | PATIENT / RECEPTIONIST | Active `SlotHold`, valid capacity | `AppointmentConfirmed` |
| `PENDING` | `expire` | `EXPIRED` | SYSTEM | Hold TTL exceeded | `AppointmentExpired` |
| `CONFIRMED` | `check-in` | `CHECKED_IN` | RECEPTIONIST | Within check-in window / grace OK | `AppointmentCheckedIn` |
| `CONFIRMED` | `reschedule` | `RESCHEDULED` | PATIENT / RECEPTIONIST | New slot confirmed atomically first | `AppointmentRescheduled` |
| `CONFIRMED` | `cancel` | `CANCELLED` | PATIENT / RECEPTIONIST | Within cancellation policy | `AppointmentCancelled` |
| `CONFIRMED` | `mark-no-show` | `NO_SHOW` | SYSTEM | Past grace period & not checked in | `AppointmentNoShow` |
| `CHECKED_IN` | `fulfill` | `FULFILLED` | SYSTEM | Visit completed event received | `AppointmentFulfilled` |

## 2. Slot Hold (`appointment-service`)
| Current State | Trigger | Target State | Actor | Guard | Event |
|---|---|---|---|---|---|
| *(new)* | `hold` | `HELD` | PATIENT / RECEPTIONIST | `available >= 1` (atomic lock) | `SlotHeld` |
| `HELD` | `confirm` | `CONFIRMED` | PATIENT / RECEPTIONIST | `now < expires_at` | `SlotHoldConfirmed` |
| `HELD` | `release` | `RELEASED` | PATIENT / SYSTEM | Not confirmed | `SlotHoldReleased` |
| `HELD` | `expire` | `EXPIRED` | SYSTEM | `now >= expires_at` | `SlotHoldExpired` |

## 3. Patient Visit (`clinical-service`)
| Current State | Trigger | Target State | Actor | Guard | Event |
|---|---|---|---|---|---|
| *(new)* | `register` | `REGISTERED` | RECEPTIONIST / SYSTEM | Unique `appointment_id` (if booked) | `PatientVisitCreated` |
| `REGISTERED` | `start` | `IN_PROGRESS` | NURSE / DOCTOR | Queue/arrival valid | `PatientVisitStarted` |
| `IN_PROGRESS` | `hold` | `ON_HOLD` | DOCTOR / SYSTEM | Pending external/decision | `PatientVisitOnHold` |
| `IN_PROGRESS` | `mark-follow-up` | `FOLLOW_UP_PENDING` | DOCTOR | Pending post-day results | `PatientVisitFollowUpPending` |
| `IN_PROGRESS` | `complete` | `COMPLETED` | DOCTOR / SYSTEM | Clinical/Financial/Pharmacy/Ops satisfied | `PatientVisitCompleted` |
| `IN_PROGRESS` | `left-early` | `LEFT_WITHOUT_COMPLETION` | RECEPTIONIST / DOCTOR | Reason recorded | `PatientVisitLeftEarly` |
| `IN_PROGRESS` | `transfer` | `TRANSFERRED` | DOCTOR | Emergency/external referral | `PatientVisitTransferred` |
| `REGISTERED` | `cancel` | `CANCELLED` | RECEPTIONIST / ADMIN | No completed encounter | `PatientVisitCancelled` |

## 4. Encounter (`clinical-service`)
`WAITING` → `start` → `IN_PROGRESS` → `wait-results` → `WAITING_FOR_RESULTS` → `results-ready` → `READY_FOR_REVIEW` → `complete` → `COMPLETED` (or `CANCELLED` prior to completion).

## 5. Queue Ticket (`reception-service`)
| Current State | Trigger | Target State | Actor | Guard | Event |
|---|---|---|---|---|---|
| *(new)* | `issue` | `WAITING` | RECEPTIONIST / SYSTEM | Valid visit/task | `QueueTicketIssued` |
| `WAITING` / `REQUEUED` | `call` | `CALLED` | Assigned Staff | Atomic lock (1 staff wins) | `QueueTicketCalled` |
| `CALLED` | `start-service` | `IN_SERVICE` | Assigned Staff | Patient physically present | `QueueTicketStarted` |
| `CALLED` | `mark-missed` | `MISSED` | Assigned Staff | Patient did not respond | `QueueTicketMissed` |
| `MISSED` | `recall` | `CALLED` | Assigned Staff | `missed_count < recall_limit` | `QueueTicketRecalled` |
| `MISSED` | `requeue` | `REQUEUED` | RECEPTIONIST | Reason recorded | `QueueTicketRequeued` |
| `IN_SERVICE` | `complete` | `COMPLETED` | Assigned Staff | Step finished | `QueueTicketCompleted` |
| `WAITING`/`MISSED`/`REQUEUED` | `cancel` | `CANCELLED` | RECEPTIONIST / SYSTEM | Visit cancelled/left early | `QueueTicketCancelled` |

## 6. Diagnostic Order (`diagnostic-service`)
`ORDERED` → (`BLOCKED` if `PREPAY` unpaid, else `READY`) → `IN_PROGRESS` → `RESULT_PENDING` → `RESULT_READY` → `VERIFIED` → `COMPLETED`. Terminal/exception states: `CANCELLED`, `REJECTED` (invalid specimen/repeat required).

## 7. Diagnostic Result (`diagnostic-service`)
`DRAFT` → `submit` → `PENDING_VERIFICATION` → `verify` → `VERIFIED` → `release` → `RELEASED`. Post-release correction creates a new version (`AMENDED`) and marks previous as `SUPERSEDED` (never overwrites history).

## 8. Workflow Task (`workflow-service`)
`PENDING` → (`BLOCKED` if deps/payment unmet, else `READY`) → `IN_PROGRESS` → `COMPLETED`.
Special transitions: `NOT_REQUIRED` (system rule), `SKIPPED` (authorized role + reason + audit), `FAILED` (timeout/error → retry/escalation), `CANCELLED` (visit cancelled/left early).

## 9. Prescription & Dispense (`clinical-service` / `pharmacy-service`)
- **Prescription**: `DRAFT` → `sign` (`DOCTOR`) → `SIGNED` (immutable). Changes create a new prescription and mark old `SUPERSEDED` (or `CANCELLED` if not dispensed).
- **StockReservation**: `RESERVED` → `CONSUMED` (dispensed) | `RELEASED` (cancelled) | `EXPIRED` (timeout).
- **Dispense**: `PENDING` → `PREPARING` → `PARTIALLY_DISPENSED` / `DISPENSED` | `CANCELLED`.

## 10. Invoice, Payment & Refund (`billing-service`)
- **Invoice**: `DRAFT` → `UNPAID` → `PARTIALLY_PAID` → `PAID` | `VOIDED`.
- **Payment**: `PENDING` → `PROCESSING` → `SUCCESS` | `FAILED` | `UNKNOWN` (reconciliation resolves) | `CANCELLED`. Refunded payments move to `PARTIALLY_REFUNDED` | `REFUNDED`.
- **Refund**: `REQUESTED` → `APPROVED` (or `REJECTED`) → `PROCESSING` → `COMPLETED` | `FAILED`.

## 11. HR & Ops (`hr-service` / `scheduling-service` / `organization-service`)
- **Shift**: `DRAFT` → `PUBLISHED` → `IN_PROGRESS` → `COMPLETED` | `CANCELLED`.
- **Incident**: `OPEN` → `ACKNOWLEDGED` → `ASSIGNED` → `IN_PROGRESS` → `RESOLVED` → `CLOSED` (or `REOPENED`).
- **Payroll**: `DRAFT` → `CALCULATED` → `PENDING_APPROVAL` → `APPROVED` → `PAID` | `CANCELLED`.
