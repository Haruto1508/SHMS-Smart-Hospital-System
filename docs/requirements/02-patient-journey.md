# SHMS — Detailed Patient Journey

## 1. End-to-End Master Flow (Happy Path)
```text
Registration / Identification
  → Online Appointment OR Walk-in Registration
  → Reception & Check-in (QR / Code / ID / Manual)
  → Patient Visit Creation + Workflow Instance Start
  → Queue Ticket Issued
  → Initial Assessment (Nurse: Vital Signs)
  → Doctor Consultation (Encounter + Preliminary Diagnosis)
  → Clinical Decision:
      [A] No diagnostics needed
      [B] One or more diagnostic orders (parallel/sequential)
  → (If B) Pre-payment if service policy = PREPAY
  → Sample Collection / Radiology Scan
  → Diagnostic Result Verification & Release
  → Doctor Review (+ Additional orders if needed)
  → Final Diagnosis & Treatment Plan
  → Prescription Signed (if medication needed)
  → Pharmacy Review & Stock Reservation
  → Billing & Payment (remaining / medication charges)
  → Medication Dispensing (full or partial)
  → Patient Visit Completion (Clinical + Financial + Pharmacy + Operational)
  → Medication Reminders & Follow-up Appointment Scheduling
```

## 2. Alternative Flows (Dynamic Journey)
1. **No Diagnostics Needed**: Doctor goes directly from preliminary diagnosis → final diagnosis → treatment plan/prescription/discharge.
2. **No Medication Needed**: Doctor completes consultation without prescription; Workflow marks pharmacy step as `NOT_REQUIRED`.
3. **Multiple Parallel Diagnostics**: Blood test, X-ray, and Ultrasound can all be `READY` simultaneously. Workflow tracks that a patient can only be physically `IN_SERVICE` at **one room** at a time, while background specimen processing & verification run in parallel.
4. **Multi-Specialty Referral**: Doctor creates referral request → new Encounter & Queue Ticket in target specialty within the same `PatientVisit`.
5. **Post-Day Results**: Encounter ends in `WAITING_FOR_RESULTS`; `PatientVisit` enters `FOLLOW_UP_PENDING`. When results are `RELEASED`, patient is notified to book/attend review.
6. **Walk-in Without Account**: Reception creates `PatientProfile` without Keycloak account. Patient completes full journey seamlessly and can optionally link an account later.

## 3. Exception Flows
| Scenario | System Handling |
|---|---|
| **Early Arrival** | Allowed within early check-in window (default 30 min); waits in queue without displacing scheduled patients. |
| **Late Arrival** | Within grace period (default 15 min) or if capacity allows: Reception dispatches to queue, reassigns doctor, converts to walk-in, or reschedules. |
| **No-Show** | Scheduled job marks `NO_SHOW` after grace period ONLY if not checked in; releases held capacity; notifies patient. |
| **Duplicate Check-in** | Idempotency key + unique constraint on `(appointment_id)` for active `PatientVisit` prevents duplicate visits/tickets. |
| **Missed Queue Call** | Ticket marked `MISSED`, `missed_count++`. Allowed to recall up to limit (default 3), requeue, or cancel. Never auto-completes service. |
| **Patient Refuses Service** | Refusal recorded with confirming staff ID. Doctor reviews impact; mandatory clinical gates cannot be silently bypassed. |
| **Patient Leaves Early** | `PatientVisit` marked `LEFT_WITHOUT_COMPLETION` with reason; pending tasks cancelled/held; reservations released; unpaid charges settled per policy. |
| **Doctor Unexpected Absence** | Coordinator locks new bookings, identifies impacted appointments/visits, finds qualified replacement or notifies patients to reschedule. |
| **Equipment Failure** | Room/equipment marked unavailable; queue paused/redirected; `Incident` created; affected tasks escalated. |
| **Payment Failed / Unknown** | Invoice stays `UNPAID`/`PROCESSING`. Do NOT release prepaid diagnostic/pharmacy fulfillment until `PaymentSucceeded`. Reconciliation job resolves `UNKNOWN`. |
| **Out-of-Stock / Expired / Recalled Drug** | System blocks reservation of invalid batches. Pharmacist records shortage, offers partial dispense if valid, or requests doctor amendment. Never auto-substitutes. |
| **Emergency Escalation** | Clinical staff escalates visit to `TRANSFERRED` (emergency protocol) regardless of slot/queue fullness. |

## 4. Four Independent Completion Dimensions
A `PatientVisit` MUST track these separately (never collapse into one status):
1. **Clinical Completion**: All required encounters, diagnostics, reviews, and diagnoses finalized.
2. **Financial Settlement**: All required charge items invoiced and paid (or waived/refunded properly).
3. **Pharmacy Fulfillment**: Prescription dispensed, partially dispensed with resolution, or `NOT_REQUIRED`.
4. **Operational Visit Closure**: Workflow instance completed and operational closure recorded.
