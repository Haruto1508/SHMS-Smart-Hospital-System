# SHMS — Distributed Transactions & Saga Designs

> **Core Principle**: Never assume `@Transactional` spans multiple microservices or Kafka is exactly-once. Every state-changing service uses **Local ACID Transaction + Transactional Outbox**, and every consumer uses **Transactional Inbox + Idempotent Processing**.

## 1. Transactional Outbox & Inbox Pattern
```text
Producer DB TX:
  1. Validate invariants & apply domain state change
  2. Insert event row into `outbox_events` (status = PENDING, event_id, aggregate_id, correlation_id)
  3. COMMIT local transaction
  4. Outbox Relay polls/streams PENDING rows → publishes to Kafka → marks PUBLISHED

Consumer DB TX:
  1. Check `inbox_events` for `event_id` + `consumer_group`
  2. If already processed → ACK & skip (idempotent)
  3. Apply business update & insert into `inbox_events`
  4. COMMIT local transaction
```

## 2. Saga 1: Check-In → Visit Creation → Queue Ticket → Workflow Start
```mermaid
sequenceDiagram
    actor R as Receptionist
    participant REC as reception-service
    participant APT as appointment-service
    participant CLN as clinical-service
    participant WF as workflow-service
    participant K as Kafka

    R->>REC: POST /check-in (Idempotency-Key)
    REC->>APT: Validate & Check-In Appointment
    APT-->>REC: AppointmentCheckedIn (status=CHECKED_IN)
    REC->>REC: Issue QueueTicket (local TX + outbox)
    REC->>K: Publish CheckInCompleted
    K-->>CLN: CheckInCompleted (inbox dedup)
    CLN->>CLN: Create PatientVisit (unique appt_id)
    CLN->>K: Publish PatientVisitCreated
    K-->>WF: PatientVisitCreated (inbox dedup)
    WF->>WF: Start WorkflowInstance + Initial Tasks
    WF->>K: Publish WorkflowStarted
    Note over REC,WF: Failure Recovery: Retry with backoff -> DLT -> Manual Intervention Alert
```
- **Consistency**: Strong within each service; eventual across services (< 1–2s typical).
- **Compensation**: If `PatientVisit` creation fails permanently after retries, emit `CheckInFailed` / create workflow incident for reception manual intervention rather than silently dropping the patient.

## 3. Saga 2: Prescription Signed → Stock Reservation → Payment → Dispense
```mermaid
sequenceDiagram
    actor D as Doctor
    participant CLN as clinical-service
    participant PHR as pharmacy-service
    participant BIL as billing-service
    actor C as Cashier
    actor P as Pharmacist
    participant K as Kafka
    participant NOT as notification-service

    D->>CLN: Sign Prescription
    CLN->>K: PrescriptionSigned
    K-->>PHR: PrescriptionSigned
    P->>PHR: Review & Reserve Stock (batch + expiry + recall check)
    PHR->>K: StockReserved (with item prices/qty)
    K-->>BIL: StockReserved -> Create ChargeItems (idempotent)
    C->>BIL: Collect Payment (Invoice -> PAID)
    BIL->>K: PaymentSucceeded
    K-->>PHR: PaymentSucceeded -> Unlock Dispense
    P->>PHR: Dispense Medication (consume reservation, create DispenseRecord)
    PHR->>K: MedicineDispensed
    K-->>NOT: MedicineDispensed -> Generate Medication Reminders
    Note over PHR,BIL: Compensation: If Payment fails/expires -> Release StockReservation!
    Note over PHR,BIL: If Paid but Stock later recalled/short -> Partial Dispense + Emit RefundRequested!
```

## 4. Saga 3: Diagnostic Order (Prepaid) → Payment → Execution → Review
1. `clinical-service` commits `ServiceRequest` + outbox `DiagnosticRequested`.
2. `diagnostic-service` creates `DiagnosticOrder` (`BLOCKED` if `PREPAY`, `READY` if `POSTPAY`).
3. `billing-service` creates idempotent `ChargeItem` keyed by `source_event_id` / `service_request_id`.
4. On `PaymentSucceeded`, `diagnostic-service` transitions `DiagnosticOrder` `BLOCKED` → `READY` and `workflow-service` unblocks the collection/scan task.
5. On order cancellation after payment, `diagnostic-service` emits `DiagnosticOrderCancelled` → `billing-service` opens a `Refund` request (never auto-refunds without verifying whether sample/scan already happened).
