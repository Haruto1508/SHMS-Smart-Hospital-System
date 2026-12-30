# SHMS — Kafka Event Contracts

> **Standards**:
> - Kafka runs in **KRaft mode** (no ZooKeeper).
> - Standard event envelope: `{ eventId, eventType, eventVersion, occurredAt, correlationId, causationId, aggregateType, aggregateId, payload }`.
> - Naming convention: `shms.<domain>.events.v1`, plus retry topic `shms.<domain>.retry.v1` and dead-letter topic `shms.<domain>.dlt.v1`.
> - Every producer writes to `outbox_events` in the same local DB transaction; every consumer deduplicates via `inbox_events (event_id, consumer_group)`.

| Topic | Event Type | Producer | Consumers | Partition Key | Idempotency Key |
|---|---|---|---|---|---|
| `shms.appointment.events.v1` | `AppointmentConfirmed`, `AppointmentRescheduled`, `AppointmentCancelled`, `AppointmentNoShow`, `SlotHoldExpired` | `appointment-service` | `notification-service`, `reporting-service` | `appointmentId` | `eventId` |
| `shms.reception.events.v1` | `CheckInCompleted`, `WalkInRegistered`, `QueueTicketIssued`, `QueueTicketCalled`, `QueueTicketMissed` | `reception-service` | `clinical-service`, `notification-service`, `reporting-service` | `patientId` / `visitId` | `eventId` |
| `shms.clinical.events.v1` | `PatientVisitCreated`, `PatientVisitCompleted`, `PatientVisitLeftEarly`, `DiagnosticRequested`, `PrescriptionSigned` | `clinical-service` | `workflow-service`, `diagnostic-service`, `pharmacy-service`, `billing-service`, `appointment-service`, `reporting-service` | `visitId` | `eventId` |
| `shms.diagnostic.events.v1` | `DiagnosticOrderReady`, `DiagnosticOrderCancelled`, `DiagnosticResultReleased`, `DiagnosticResultAmended`, `EquipmentIncidentReported` | `diagnostic-service` | `clinical-service`, `workflow-service`, `billing-service`, `notification-service` | `visitId` | `eventId` |
| `shms.workflow.events.v1` | `WorkflowStarted`, `WorkflowTaskReady`, `WorkflowTaskCompleted`, `WorkflowTaskSkipped`, `WorkflowEscalated` | `workflow-service` | `reception-service`, `notification-service`, `reporting-service` | `visitId` | `eventId` |
| `shms.billing.events.v1` | `InvoiceIssued`, `PaymentSucceeded`, `PaymentFailed`, `PaymentUnknown`, `RefundCompleted` | `billing-service` | `diagnostic-service`, `pharmacy-service`, `workflow-service`, `notification-service`, `reporting-service` | `visitId` | `eventId` |
| `shms.pharmacy.events.v1` | `StockReserved`, `StockReservationReleased`, `MedicineDispensed`, `MedicationShortageRecorded` | `pharmacy-service` | `billing-service`, `workflow-service`, `notification-service`, `reporting-service` | `prescriptionId` | `eventId` |
| `shms.scheduling.events.v1` | `ShiftPublished`, `DoctorAbsenceReported`, `StaffReassigned` | `scheduling-service` | `appointment-service`, `notification-service`, `reporting-service` | `doctorId` | `eventId` |

## Retry & DLT Policy
- Transient consumer errors: retry 3 times with exponential backoff (`1s → 5s → 30s`) via retry topic.
- Permanent / poison-pill errors: route to `*.dlt.v1`, record operational alert/incident, never silently drop clinical or financial events.
- Schema evolution: additive optional fields only within `v1`; breaking changes require a new `v2` event contract.
