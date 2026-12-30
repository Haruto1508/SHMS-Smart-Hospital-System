# SHMS — Business Rules, Policy Configuration & Exception Catalog

## 1. Non-Negotiable Core Business Rules
- **BR-01 (No Overbooking)**: Capacity is enforced atomically inside a DB transaction using constraints and optimistic/pessimistic locking (never rely solely on Redis locks or frontend values).
- **BR-02 (Single Visit per Appointment)**: One `Appointment` maps to at most one valid `PatientVisit`.
- **BR-03 (Walk-in Allowed)**: Walk-in patients do not require an `Appointment` or a Keycloak account.
- **BR-04 (Money Precision)**: Monetary amounts strictly use `BigDecimal` / `NUMERIC(19, 4)`. Never `float` or `double`.
- **BR-05 (No Negative Inventory)**: Stock reservations and dispenses validate `available_qty >= requested_qty` transactionally; expired or recalled batches are strictly blocked.
- **BR-06 (No Duplicate Financial/Pharmacy Records)**: Charge items, invoices, payments, and dispense records enforce idempotency keys and unique business constraints.
- **BR-07 (Signed Prescriptions Only)**: Pharmacy can only review/dispense `SIGNED` prescriptions; pharmacists cannot alter prescribed drugs or dosages.
- **BR-08 (No Arbitrary Status Patching)**: State changes occur only through command endpoints (e.g., `/confirm`, `/check-in`, `/verify`, `/dispense`, `/refund`) with guard validation.
- **BR-09 (Immutable Confirmed Records)**: Confirmed medical records, diagnostic results, and financial transactions are never hard-deleted; use amendments/reversals with Audit Logs.
- **BR-10 (Privacy Minimization)**: QR codes contain opaque tokens only. Public queue boards display ticket numbers and rooms only—never diagnoses or full sensitive PII.

## 2. Configurable Policy Defaults (Development Seed)
Policies can be scoped by `hospital_id`, `department_id`, `service_id`, or `doctor_id`, with `effective_date` and `policy_version`. Business operations snapshot the applied policy version so retroactive policy changes do not corrupt history.

| Policy Key | Default (Dev Seed) | Scope |
|---|---|---|
| `appointment.booking_horizon_days` | `30` days | Hospital / Dept |
| `appointment.slot_hold_minutes` | `5` minutes | Hospital / Service |
| `appointment.early_checkin_minutes` | `30` minutes | Hospital / Dept |
| `appointment.late_grace_minutes` | `15` minutes | Hospital / Dept |
| `appointment.cancellation_deadline_hours` | `2` hours | Hospital / Service |
| `queue.recall_limit` | `3` attempts | Dept / Room |
| `notification.appointment_reminder_hours` | `24` hours | Hospital |
| `service.payment_policy` | `PREPAY` / `POSTPAY` / `EXEMPT` | Service |

## 3. Standard Business Exception Catalog
All API errors return a standard RFC 7807 / structured error envelope containing `code`, `message`, `correlationId`, `timestamp`, and `details`.

| Domain | Key Error Codes |
|---|---|
| **Appointment** | `APPOINTMENT_DATE_IN_PAST`, `APPOINTMENT_BOOKING_WINDOW_CLOSED`, `APPOINTMENT_SLOT_FULL`, `APPOINTMENT_SLOT_UNAVAILABLE`, `APPOINTMENT_HOLD_EXPIRED`, `APPOINTMENT_DUPLICATED`, `APPOINTMENT_ALREADY_CHECKED_IN`, `APPOINTMENT_CANCELLATION_NOT_ALLOWED`, `APPOINTMENT_RESCHEDULE_NOT_ALLOWED`, `APPOINTMENT_NO_SHOW`, `PATIENT_LATE_ARRIVAL`, `DOCTOR_UNAVAILABLE`, `DOCTOR_SHIFT_CHANGED`, `SERVICE_UNAVAILABLE` |
| **Reception** | `PATIENT_NOT_FOUND`, `PATIENT_IDENTITY_NOT_VERIFIED`, `PATIENT_PROFILE_DUPLICATED`, `PATIENT_VISIT_ALREADY_CREATED`, `CHECK_IN_NOT_ALLOWED`, `WALK_IN_CAPACITY_FULL`, `RECEPTION_ASSIGNMENT_FAILED` |
| **Queue** | `QUEUE_TICKET_NOT_FOUND`, `QUEUE_TICKET_ALREADY_CALLED`, `QUEUE_TICKET_ALREADY_COMPLETED`, `QUEUE_TICKET_MISSED`, `QUEUE_TICKET_NOT_READY`, `QUEUE_ROOM_UNAVAILABLE`, `QUEUE_TRANSFER_NOT_ALLOWED`, `QUEUE_PRIORITY_NOT_AUTHORIZED` |
| **Workflow** | `WORKFLOW_NOT_FOUND`, `WORKFLOW_NOT_ACTIVE`, `WORKFLOW_TASK_NOT_READY`, `WORKFLOW_PREREQUISITE_NOT_MET`, `WORKFLOW_TASK_ALREADY_COMPLETED`, `WORKFLOW_TASK_SKIP_NOT_ALLOWED`, `WORKFLOW_TASK_ASSIGNMENT_INVALID`, `WORKFLOW_TASK_TIMEOUT`, `WORKFLOW_COMPENSATION_REQUIRED`, `WORKFLOW_MANUAL_INTERVENTION_REQUIRED` |
| **Clinical** | `ENCOUNTER_NOT_FOUND`, `ENCOUNTER_ALREADY_STARTED`, `ENCOUNTER_ALREADY_COMPLETED`, `CLINICAL_ACCESS_DENIED`, `CLINICAL_RESULT_NOT_READY`, `CLINICAL_REQUIRED_RESULT_NOT_REVIEWED`, `CLINICAL_SERVICE_REFUSED`, `CLINICAL_RECORD_AMENDMENT_REQUIRED`, `PATIENT_VISIT_COMPLETION_NOT_ALLOWED` |
| **Diagnostic** | `DIAGNOSTIC_ORDER_NOT_FOUND`, `DIAGNOSTIC_ORDER_NOT_READY`, `DIAGNOSTIC_PAYMENT_REQUIRED`, `DIAGNOSTIC_PREPARATION_REQUIRED`, `SPECIMEN_INVALID`, `SPECIMEN_LOST`, `SPECIMEN_DUPLICATED`, `DIAGNOSTIC_EQUIPMENT_UNAVAILABLE`, `DIAGNOSTIC_RESULT_NOT_VERIFIED`, `DIAGNOSTIC_RESULT_AMENDMENT_REQUIRED` |
| **Prescription** | `PRESCRIPTION_NOT_FOUND`, `PRESCRIPTION_NOT_SIGNED`, `PRESCRIPTION_ALREADY_SIGNED`, `PRESCRIPTION_CANCELLED`, `PRESCRIPTION_SUPERSEDED`, `PRESCRIPTION_MODIFICATION_NOT_ALLOWED`, `PRESCRIPTION_ALREADY_DISPENSED` |
| **Pharmacy** | `MEDICATION_NOT_FOUND`, `MEDICATION_OUT_OF_STOCK`, `MEDICATION_INSUFFICIENT_STOCK`, `MEDICATION_EXPIRED`, `MEDICATION_RECALLED`, `STOCK_RESERVATION_EXPIRED` |
| **Billing** | `INVOICE_NOT_FOUND`, `INVOICE_ALREADY_PAID`, `PAYMENT_FAILED`, `PAYMENT_STATUS_UNKNOWN`, `PAYMENT_DUPLICATED`, `REFUND_NOT_ALLOWED`, `REFUND_APPROVAL_REQUIRED`, `CASHIER_SHIFT_NOT_OPEN` |
