# SHMS — QA Test Matrix & Acceptance Verification

## 1. Existing Unit Tests (Backend — 34 Tests Passing)
| Module (`backend/...`) | Test Classes / Focus | Verified Business Rule / Invariant |
|---|---|---|
| `shared/common-core` | `FrontendMessageAndErrorCodeTest` | `ErrorMessageCode`, `ResponseMessageCode`, `FrontendMessageResponse` |
| `shared/common-security` | Multi-issuer & role converter tests | Dual-realm Keycloak JWT decoding & role mapping |
| `shared/common-messaging` | `DomainEventFactory` / serializer tests | Outbox event envelope & JSON serialization |
| `gateway` (`shms-gateway`) | `AuthSessionControllerTest` | Access token role decoding, UserInfo invalidation for deleted users |
| `modules/patient` | `PatientIdentifierUtilsTest`, `CreatePatientUseCaseTest` | MRN normalization & duplicate profile rejection (`ConflictException`) |
| `modules/scheduling` | `ShiftConflictUtilsTest`, `CreateShiftUseCaseTest` | Time overlap detection & room conflict rejection |
| `modules/appointment` | `AppointmentCodeUtilsTest`, `HoldSlotUseCaseTest` | Booking code/opaque QR tokens & full-slot rejection (`APPOINTMENT_SLOT_FULL`) |
| `modules/reception` | `QueueNumberUtilsTest`, `RecallQueueTicketUseCaseTest` | Ticket formatting & recall limit enforcement (`QUEUE_RECALL_LIMIT_EXCEEDED`) |
| `modules/clinical` | `SignPrescriptionUseCaseTest` | Locking `DRAFT` → `SIGNED`, rejecting re-sign/edit |
| `modules/workflow` | `WorkflowGuardUtilsTest` | Optional-only authorized skip with non-blank reason |
| `modules/diagnostic` | `SpecimenCodeUtilsTest`, `CreateDiagnosticOrderUseCaseTest` | Unique specimen code; `PREPAY` starts `BLOCKED`, `POSTPAY` starts `READY` |
| `modules/billing` | `RecordPaymentUseCaseTest` | Exact `BigDecimal` settlement & overpayment rejection |
| `modules/pharmacy` | `BatchEligibilityUtilsTest` | Expired, recalled & insufficient batch blocking |
| `modules/notification` | Notification use-case tests | Delivery & reminder logic |
| `modules/hr` | HR use-case tests | Leave & payroll rules |
| `modules/cms` | CMS use-case tests | Content publish flow |
| `modules/organization` | *(Pending)* | Needs unit tests |
| `modules/reporting` | *(Pending)* | Needs unit tests |

*(Verified with `.\mvnw.cmd clean install` in `backend/`: **23/23 modules BUILD SUCCESS, 34/34 tests PASS**.)*

## 2. Mandatory Future Integration / Concurrency / E2E Test Matrix
| Category | Scenario | Expected Outcome |
|---|---|---|
| **Concurrency** | 2 concurrent `HoldSlotUseCase` requests for last seat | Exactly 1 succeeds, 1 returns `409 APPOINTMENT_SLOT_FULL` |
| **Concurrency** | 2 concurrent `CallQueueTicketUseCase` calls on same ticket | Exactly 1 succeeds, 1 returns `409` |
| **Concurrency** | 2 concurrent `ReserveStockUseCase` requests for last unit | Exactly 1 succeeds, 1 returns `409 MEDICATION_INSUFFICIENT_STOCK` |
| **Idempotency** | Repeated `confirm`, `check-in`, and `payment` with same `Idempotency-Key` | Returns original record; zero duplicates |
| **Security / RBAC** | `ADMIN` tries to sign prescription or verify lab result | `403 Forbidden` |
| **Privacy** | Inspect QR token & `/api/v1/queues/public-display` response | Zero names, emails, phones, diagnoses, or results |
| **Failure Recovery** | Kafka consumer receives duplicate `event_id` | Ignored safely via `inbox_events` |
| **E2E (Playwright)** | Online booking → check-in → consultation → lab → payment → dispense | All 4 frontend apps complete flow without console errors |
