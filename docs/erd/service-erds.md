# SHMS — Per-Module ERDs (Schema per Module in `shms_db`)

> **Rule (Updated 2026-12-30)**: In the **Modular Monolith** runtime, all 14 domain modules share one PostgreSQL database (`shms_db`) with **one isolated schema per module** (`shms_db.<module>`, matching each section below — e.g. `patient_db` → `shms_db.patient`, `appointment_db` → `shms_db.appointment`, etc.). Cross-module references store UUID/public IDs only—never foreign keys or JPA joins across schemas. Each schema maintains its own `flyway_schema_history`, `outbox_events`, and `inbox_events` tables. `keycloak_db` remains a separate database.

## 1. `patient_db` (`patient-service`)
```mermaid
erDiagram
    PATIENTS ||--o{ PATIENT_IDENTIFIERS : has
    PATIENTS ||--o{ PATIENT_GUARDIANS : authorizes
    PATIENTS {
        uuid id PK
        string mrn UK
        string keycloak_user_id
        string full_name
        date date_of_birth
        string gender
        string phone
        string email
        boolean identity_verified
        string status
        int version
    }
    PATIENT_IDENTIFIERS {
        uuid id PK
        uuid patient_id FK
        string type
        string value
    }
    PATIENT_GUARDIANS {
        uuid id PK
        uuid patient_id FK
        uuid guardian_patient_id
        string relationship
        string scope
        date valid_until
    }
```

## 2. `organization_db` (`organization-service`)
```mermaid
erDiagram
    HOSPITALS ||--o{ DEPARTMENTS : contains
    DEPARTMENTS ||--o{ ROOMS : has
    DEPARTMENTS ||--o{ SERVICE_CATALOG : offers
    DEPARTMENTS ||--o{ STAFF_PROFILES : employs
    DEPARTMENTS {
        uuid id PK
        uuid hospital_id FK
        string code UK
        string name
        boolean active
    }
    ROOMS {
        uuid id PK
        uuid department_id FK
        string room_number
        string room_type
        string status
    }
    STAFF_PROFILES {
        uuid id PK
        string keycloak_user_id
        uuid department_id FK
        string staff_code UK
        string position
        string license_number
        boolean active
    }
    SERVICE_CATALOG {
        uuid id PK
        uuid department_id FK
        string service_code UK
        string name
        decimal base_price
        string payment_policy
        int duration_minutes
        boolean active
    }
    BUSINESS_POLICIES {
        uuid id PK
        string policy_key
        string scope_type
        uuid scope_id
        string policy_value
        int policy_version
        date effective_date
    }
```

## 3. `scheduling_db` & `appointment_db`
```mermaid
erDiagram
    WORKING_SHIFTS ||--o{ STAFF_ASSIGNMENTS : assigns
    WORKING_SHIFTS {
        uuid id PK
        uuid department_id
        uuid room_id
        date shift_date
        time start_time
        time end_time
        string status
        int version
    }
    STAFF_ASSIGNMENTS {
        uuid id PK
        uuid shift_id FK
        uuid staff_id
        string role
        string status
    }
    APPOINTMENT_SLOTS ||--o{ SLOT_HOLDS : reserves
    APPOINTMENT_SLOTS ||--o{ APPOINTMENTS : books
    APPOINTMENT_SLOTS {
        uuid id PK
        uuid doctor_id
        uuid department_id
        uuid service_id
        uuid room_id
        datetime start_at
        datetime end_at
        int total_capacity
        int booked_count
        int held_count
        string status
        int version
    }
    SLOT_HOLDS {
        uuid id PK
        uuid slot_id FK
        uuid patient_id
        string idempotency_key UK
        datetime expires_at
        string status
    }
    APPOINTMENTS {
        uuid id PK
        string booking_code UK
        string qr_token UK
        uuid slot_id FK
        uuid patient_id
        uuid doctor_id
        uuid department_id
        uuid service_id
        string status
        string idempotency_key UK
        int version
    }
```

## 4. `reception_db` (`reception-service`)
```mermaid
erDiagram
    CHECK_IN_RECORDS ||--o{ QUEUE_TICKETS : issues
    CHECK_IN_RECORDS {
        uuid id PK
        uuid appointment_id
        uuid patient_id
        string source
        string idempotency_key UK
        datetime checked_in_at
        uuid receptionist_id
    }
    QUEUE_TICKETS {
        uuid id PK
        uuid check_in_id FK
        uuid patient_visit_id
        uuid workflow_task_id
        uuid department_id
        uuid room_id
        string queue_number
        int priority
        string status
        int missed_count
        uuid assigned_staff_id
        int version
    }
```

## 5. `clinical_db` (`clinical-service`)
```mermaid
erDiagram
    PATIENT_VISITS ||--o{ ENCOUNTERS : contains
    ENCOUNTERS ||--o{ VITAL_SIGNS : records
    ENCOUNTERS ||--o{ SERVICE_REQUESTS : orders
    ENCOUNTERS ||--o{ PRESCRIPTIONS : authors
    PRESCRIPTIONS ||--o{ PRESCRIPTION_ITEMS : includes
    PATIENT_VISITS {
        uuid id PK
        uuid patient_id
        uuid appointment_id
        string source
        string clinical_status
        string financial_status
        string pharmacy_status
        string operational_status
        int version
    }
    ENCOUNTERS {
        uuid id PK
        uuid visit_id FK
        uuid doctor_id
        uuid department_id
        string prelim_diagnosis
        string final_diagnosis
        string status
        int version
    }
    SERVICE_REQUESTS {
        uuid id PK
        uuid encounter_id FK
        uuid service_id
        string payment_policy
        boolean required_flag
        string status
    }
    PRESCRIPTIONS {
        uuid id PK
        uuid encounter_id FK
        uuid doctor_id
        string status
        datetime signed_at
        int version
    }
```

## 6. `diagnostic_db` (`diagnostic-service`)
```mermaid
erDiagram
    DIAGNOSTIC_ORDERS ||--o{ SPECIMENS : collects
    DIAGNOSTIC_ORDERS ||--o{ DIAGNOSTIC_RESULTS : produces
    DIAGNOSTIC_ORDERS {
        uuid id PK
        uuid service_request_id UK
        uuid visit_id
        uuid patient_id
        string order_type
        string payment_policy
        string status
        int version
    }
    SPECIMENS {
        uuid id PK
        uuid order_id FK
        string specimen_code UK
        string quality_status
        datetime collected_at
    }
    DIAGNOSTIC_RESULTS {
        uuid id PK
        uuid order_id FK
        int result_version
        string status
        text summary
        string object_storage_key
        uuid verified_by
        datetime verified_at
    }
```

## 7. `workflow_db` (`workflow-service`)
```mermaid
erDiagram
    WORKFLOW_INSTANCES ||--o{ WORKFLOW_TASKS : orchestrates
    WORKFLOW_INSTANCES {
        uuid id PK
        uuid visit_id UK
        uuid patient_id
        string definition_code
        int definition_version
        string status
        string correlation_id
    }
    WORKFLOW_TASKS {
        uuid id PK
        uuid instance_id FK
        string task_type
        uuid department_id
        uuid room_id
        uuid assigned_staff_id
        boolean required_flag
        string status
        int retry_count
        string skip_reason
        uuid approved_by
        datetime due_at
    }
```

## 8. `billing_db` (`billing-service`) & `pharmacy_db` (`pharmacy-service`)
```mermaid
erDiagram
    INVOICES ||--o{ INVOICE_ITEMS : contains
    INVOICES ||--o{ PAYMENTS : receives
    PAYMENTS ||--o{ REFUNDS : refunds
    CHARGE_ITEMS {
        uuid id PK
        uuid visit_id
        string source_type
        uuid source_id
        string idempotency_key UK
        decimal amount
        string status
    }
    INVOICES {
        uuid id PK
        string invoice_no UK
        uuid visit_id
        decimal total_amount
        decimal paid_amount
        string status
        int version
    }
    PAYMENTS {
        uuid id PK
        uuid invoice_id FK
        string idempotency_key UK
        string method
        decimal amount
        string status
    }
    MEDICATIONS ||--o{ MEDICATION_BATCHES : tracks
    MEDICATION_BATCHES ||--o{ STOCK_RESERVATIONS : reserves
    DISPENSE_RECORDS ||--o{ DISPENSE_ITEMS : contains
    MEDICATION_BATCHES {
        uuid id PK
        uuid medication_id FK
        string batch_number
        date expiry_date
        boolean recalled
        int on_hand_qty
        int reserved_qty
        int version
    }
    STOCK_RESERVATIONS {
        uuid id PK
        uuid batch_id FK
        uuid prescription_id
        int qty
        string status
        datetime expires_at
    }
    DISPENSE_RECORDS {
        uuid id PK
        uuid prescription_id
        string idempotency_key UK
        string status
        uuid pharmacist_id
        datetime dispensed_at
    }
```
*(Note: `hr_db`, `notification_db`, `cms_db`, and `reporting_db` follow the same isolated Database-per-Service convention and will include detailed migrations in their respective implementation phases.)*
