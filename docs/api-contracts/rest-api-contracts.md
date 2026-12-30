# SHMS — REST API Contracts (Gateway Prefix `/api/v1`)

> **Conventions**:
> - All mutating commands accept `Idempotency-Key` header where duplicate execution is risky.
> - Command-oriented endpoints (NO generic `PATCH /{id}/status`).
> - Standard error response: `{ "code", "message", "correlationId", "timestamp", "details" }`.
> - All responses propagate `X-Correlation-Id`.

## 1. Patient Service (`/api/v1/patients`)
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `GET` | `/patients/search?q=` | `RECEPTIONIST`, `DOCTOR`, `NURSE` | Search & duplicate check |
| `POST` | `/patients` | `RECEPTIONIST` | Create patient profile (account optional) |
| `GET` | `/patients/{id}` | `OWN`, `ASSIGNED`, `RECEPTIONIST` | Get profile |
| `POST` | `/patients/{id}/link-account` | `PATIENT`, `RECEPTIONIST` | Link verified Keycloak account |
| `POST` | `/patients/{id}/guardians` | `PATIENT` (`OWN`), `RECEPTIONIST` | Add authorized relative/guardian |

## 2. Organization & Scheduling (`/api/v1/org`, `/api/v1/scheduling`)
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `GET` | `/org/departments`, `/org/services`, `/org/doctors` | `PUBLIC` | Public catalog & reference prices |
| `POST` | `/org/departments`, `/org/rooms`, `/org/services` | `ADMIN` | Master data management |
| `POST` | `/scheduling/shifts` | `STAFF_COORDINATOR` | Create working shift (conflict check) |
| `POST` | `/scheduling/shifts/{id}/publish` | `STAFF_COORDINATOR` | Publish shift |
| `POST` | `/scheduling/shifts/{id}/report-absence` | `STAFF_COORDINATOR` | Handle unexpected doctor absence |
| `GET` | `/scheduling/availability` | `PUBLIC` / `PATIENT` / `STAFF` | Query doctor/room availability |

## 3. Appointment Service (`/api/v1/appointments`)
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `GET` | `/appointments/slots?departmentId=&date=` | `PATIENT`, `RECEPTIONIST` | List available slots |
| `POST` | `/appointments/holds` | `PATIENT`, `RECEPTIONIST` | Hold slot temporarily (TTL) |
| `POST` | `/appointments/confirm` | `PATIENT`, `RECEPTIONIST` | Confirm booking from hold (`Idempotency-Key`) |
| `POST` | `/appointments/{id}/reschedule` | `PATIENT` (`OWN`), `RECEPTIONIST` | Atomic reschedule |
| `POST` | `/appointments/{id}/cancel` | `PATIENT` (`OWN`), `RECEPTIONIST` | Cancel & release slot |

## 4. Reception & Queue (`/api/v1/reception`, `/api/v1/queues`)
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `POST` | `/reception/check-in` | `RECEPTIONIST` | Check-in via QR/Code/ID (`Idempotency-Key`) |
| `POST` | `/reception/walk-in` | `RECEPTIONIST` | Register & queue walk-in patient |
| `GET` | `/queues/public-display?departmentId=` | `PUBLIC` | Sanitized ticket/room display (NO PII) |
| `POST` | `/queues/{ticketId}/call` | Assigned Staff | Atomic ticket call |
| `POST` | `/queues/{ticketId}/start` | Assigned Staff | Patient present, start service |
| `POST` | `/queues/{ticketId}/mark-missed` | Assigned Staff | Mark missed & increment count |
| `POST` | `/queues/{ticketId}/recall` | Assigned Staff | Recall missed ticket (`<= recall_limit`) |
| `POST` | `/queues/{ticketId}/requeue` | `RECEPTIONIST` | Requeue with reason |
| `POST` | `/queues/{ticketId}/complete` | Assigned Staff | Complete ticket |

## 5. Clinical & Workflow (`/api/v1/clinical`, `/api/v1/workflows`)
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `GET` | `/clinical/visits/{visitId}` | `OWN`, `ASSIGNED` | Visit summary & 4 completion flags |
| `POST` | `/clinical/encounters/{id}/start` | `DOCTOR` (`ASSIGNED`) | Begin consultation |
| `POST` | `/clinical/encounters/{id}/vitals` | `NURSE`, `DOCTOR` | Record vital signs |
| `POST` | `/clinical/encounters/{id}/service-requests` | `DOCTOR` | Order lab/radiology services |
| `POST` | `/clinical/encounters/{id}/prescriptions` | `DOCTOR` | Draft prescription |
| `POST` | `/clinical/prescriptions/{id}/sign` | `DOCTOR` | Sign prescription (immutable) |
| `POST` | `/clinical/encounters/{id}/complete` | `DOCTOR` | Complete encounter |
| `GET` | `/workflows/visits/{visitId}` | `OWN`, `ASSIGNED`, `STAFF_COORD` | Patient Journey timeline & tasks |
| `POST` | `/workflows/tasks/{taskId}/skip` | `DOCTOR` / `DEPT_MGR` | Authorized skip with reason & audit |

## 6. Diagnostic, Billing & Pharmacy
| Method | Endpoint | Permission / Role | Description |
|---|---|---|---|
| `POST` | `/diagnostics/orders/{id}/specimens` | `LAB_TECHNICIAN` | Collect & label specimen |
| `POST` | `/diagnostics/orders/{id}/results` | `LAB_TECH` / `RAD_TECH` | Submit draft result / image key |
| `POST` | `/diagnostics/results/{id}/verify` | `DIAGNOSTIC_REVIEWER` | Verify & release result |
| `POST` | `/billing/invoices` | `CASHIER` | Create invoice from charge items |
| `POST` | `/billing/invoices/{id}/payments` | `CASHIER` | Record payment (`Idempotency-Key`) |
| `POST` | `/billing/payments/{id}/refunds` | `CASHIER` (req) / `ADMIN` (approve) | Refund flow |
| `POST` | `/pharmacy/prescriptions/{id}/reserve` | `PHARMACIST` | Validate & reserve valid batches |
| `POST` | `/pharmacy/prescriptions/{id}/dispense` | `PHARMACIST` | Dispense full/partial (`Idempotency-Key`) |
