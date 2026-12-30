# SHMS — Use Case Catalog & Core Specifications

Priority levels: **P0** (Core Business — MVP Must Have), **P1** (Important), **P2** (Enhancement), **P3** (Future).

## 1. Use Case Catalog by Domain

### Domain A: Public Website & CMS
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-CMS-01 | Browse homepage, departments, doctors, services & reference prices | GUEST | P1 |
| UC-CMS-02 | Manage banners, news, announcements, FAQs & public doctor profiles | ADMIN | P2 |

### Domain B: Identity & Patient Management
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-PAT-01 | Register & authenticate account via Keycloak OIDC | GUEST / PATIENT | P0 |
| UC-PAT-02 | Search & detect duplicate patient profiles | RECEPTIONIST | P0 |
| UC-PAT-03 | Create patient profile (with or without account) | RECEPTIONIST | P0 |
| UC-PAT-04 | Link user account to existing walk-in patient profile after verification | PATIENT / RECEPTIONIST | P1 |
| UC-PAT-05 | Manage authorized relatives / guardians for record access | PATIENT | P1 |

### Domain C: Organization, HR & Scheduling
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-ORG-01 | Manage departments, specialties, rooms, equipment & service catalog/prices | ADMIN | P0 |
| UC-SCH-01 | Create shift templates, working shifts & staff assignments with conflict check | STAFF_COORDINATOR | P0 |
| UC-SCH-02 | Query doctor/room/equipment availability & capacity | PATIENT / SYSTEM | P0 |
| UC-SCH-03 | Handle unexpected doctor absence & reassign/notify affected appointments | STAFF_COORDINATOR | P1 |
| UC-HR-01 | Manage contracts, attendance, leave requests & overtime | HR_MANAGER / STAFF | P2 |
| UC-HR-02 | Calculate, approve payroll & publish payslips | HR_MANAGER / ADMIN | P2 |

### Domain D: Appointment, Reception & Queue
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-APT-01 | Hold appointment slot temporarily (configurable TTL) | PATIENT | P0 |
| UC-APT-02 | Confirm online appointment booking (atomic capacity check + idempotency) | PATIENT | P0 |
| UC-APT-03 | Reschedule appointment without losing existing slot on failure | PATIENT / RECEPTIONIST | P0 |
| UC-APT-04 | Cancel appointment & release capacity | PATIENT / RECEPTIONIST | P0 |
| UC-APT-05 | Expire stale slot holds & mark NO_SHOW appointments | SYSTEM | P0 |
| UC-REC-01 | Check-in booked patient (Code/QR/ID/manual) → Create Visit + Queue + Workflow | RECEPTIONIST | P0 |
| UC-REC-02 | Register & check-in walk-in patient (no account required) | RECEPTIONIST | P0 |
| UC-REC-03 | Handle early / late arrivals & waiting list | RECEPTIONIST | P1 |
| UC-QUE-01 | Call, start, recall, mark missed, requeue or transfer queue ticket | Staff | P0 |
| UC-QUE-02 | Display sanitized realtime queue board (no PII/clinical data) | PUBLIC Display | P0 |

### Domain E: Clinical / EMR & Workflow
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-CLN-01 | Record initial assessment & vital signs | NURSE | P0 |
| UC-CLN-02 | Conduct consultation (Encounter, symptoms, history/allergies, prelim diagnosis) | DOCTOR | P0 |
| UC-CLN-03 | Create clinical service requests (single, parallel, or sequential) | DOCTOR | P0 |
| UC-CLN-04 | Review verified diagnostic results & finalize diagnosis / treatment plan | DOCTOR | P0 |
| UC-CLN-05 | Create, sign, amend or supersede prescription | DOCTOR | P0 |
| UC-CLN-06 | Complete Encounter, discharge visit or record follow-up / left-early | DOCTOR | P0 |
| UC-WF-01 | Orchestrate dynamic Patient Journey tasks & dependencies | SYSTEM | P0 |
| UC-WF-02 | Perform authorized skip of optional/eligible task with audit reason | DOCTOR / DEPT_MGR | P1 |
| UC-WF-03 | Handle workflow timeout, retry, escalation & manual intervention | STAFF_COORDINATOR / SYSTEM | P1 |

### Domain F: Diagnostic Services (LIS & RIS)
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-DIA-01 | Collect, label, track & validate lab specimens | LAB_TECHNICIAN | P0 |
| UC-DIA-02 | Enter lab results & submit for verification | LAB_TECHNICIAN | P0 |
| UC-DIA-03 | Perform radiology scan, upload images & submit technical notes | RADIOLOGY_TECHNICIAN | P0 |
| UC-DIA-04 | Verify, release, amend or request repeat diagnostic test | DIAGNOSTIC_REVIEWER | P0 |
| UC-DIA-05 | Record equipment failure / invalid specimen & trigger incident | LAB / RAD TECH | P1 |

### Domain G: Billing, Payment & Pharmacy
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-BIL-01 | Generate idempotent Charge Items from clinical/pharmacy events | SYSTEM / CASHIER | P0 |
| UC-BIL-02 | Create invoice & collect payment (Cash/Transfer/Mock) | CASHIER | P0 |
| UC-BIL-03 | Handle failed/unknown payment & idempotent reconciliation | CASHIER / SYSTEM | P0 |
| UC-BIL-04 | Request & approve refunds | CASHIER / ADMIN | P1 |
| UC-BIL-05 | Open/close cashier shift & reconcile totals | CASHIER | P1 |
| UC-PHR-01 | Review signed prescription & reserve valid non-expired/non-recalled stock | PHARMACIST | P0 |
| UC-PHR-02 | Dispense full or partial prescription after payment check | PHARMACIST | P0 |
| UC-PHR-03 | Record stock intake, adjustments, expiry & recall blocks | PHARMACIST | P1 |

### Domain H: Notification, Incident & Reporting
| ID | Use Case | Primary Actor | Priority |
|---|---|---|---|
| UC-NOT-01 | Send appointment confirmation, queue & result-ready notifications | SYSTEM | P0 |
| UC-NOT-02 | Generate medication schedule & send reminders from dispensed items | SYSTEM | P1 |
| UC-INC-01 | Report, assign, track & resolve operational/HR/workflow incidents | Staff / Coord / Admin | P1 |
| UC-REP-01 | View operational, financial, pharmacy & HR dashboards | ADMIN / DEPT_MGR | P2 |

### Future Expansion (P3)
- Multi-branch hospital management, Inpatient/Bed management, Surgery, Insurance claims (BHYT), Telemedicine, HL7 FHIR / DICOM-PACS adapters.

---

## 2. Detailed Core Use Case Specification (Example: UC-APT-02)
- **Actor**: `PATIENT` (with valid `SlotHold`)
- **Preconditions**: Active `SlotHold` in `HELD` status (not expired), valid `Idempotency-Key` header.
- **Main Flow**:
  1. Patient confirms booking with `holdId` and `reasonForVisit`.
  2. `appointment-service` locks hold/slot row, verifies hold is `HELD` and not expired, verifies capacity & rules.
  3. Atomically transitions `SlotHold` → `CONFIRMED`, decrements available slot capacity (DB constraint prevents `< 0`), creates `Appointment` (`CONFIRMED`) with unique booking code & opaque QR token.
  4. Saves `AppointmentConfirmed` event to Outbox table in same local DB transaction.
  5. Outbox relay publishes event to Kafka; `notification-service` sends booking confirmation & QR code.
- **Alternative Flow**: Patient selects "auto-assign doctor" → `appointment-service` queries available eligible doctor from `scheduling-service` and holds that slot.
- **Exception Flows**:
  - Hold expired (race with expiration job): returns `APPOINTMENT_HOLD_EXPIRED` (HTTP 409).
  - Duplicate request with same `Idempotency-Key`: returns original `Appointment` response safely.
  - Slot full: returns `APPOINTMENT_SLOT_FULL` (HTTP 409).
