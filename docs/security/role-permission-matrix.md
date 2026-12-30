# SHMS — Role Permission Matrix (RBAC / PBAC / Scope)

> **Security Rule**: Keycloak handles authentication and role/claim issuance. **Every Business Microservice** MUST enforce permission checks, resource ownership, and department scoping independently. `ADMIN` does **not** automatically have permission to modify medical records, diagnoses, prescriptions, or lab results.

## Legend
- **R**: Read | **C**: Create | **U**: Update / Amend | **A**: Approve / Verify / Sign | **X**: Cancel / Void
- **Scope**: `OWN` (self/authorized relative), `DEPT` (assigned department), `ASSIGNED` (assigned patient/task/shift), `ALL` (hospital-wide), `PUBLIC` (unauthenticated)
- **Approval**: `*` requires secondary approval or signed authorization + Audit Log

## 1. Matrix by Actor & Resource Domain

| Resource / Action | GUEST | PATIENT | RECEPTIONIST | DOCTOR | NURSE | LAB_TECH | RAD_TECH | DIAG_REVIEWER | PHARMACIST | CASHIER | STAFF_COORD | HR_MGR | DEPT_MGR | ADMIN | SYSTEM |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Public CMS / Doctors / Services | R (`PUBLIC`) | R | R | R | R | R | R | R | R | R | R | R | R | CRUD (`ALL`) | - |
| Patient Profile & Identifiers | - | RU (`OWN`) | CRU (`ALL`) | R (`ASSIGNED`) | R (`ASSIGNED`) | R (`ASSIGNED`) | R (`ASSIGNED`) | R (`ASSIGNED`) | R (`ASSIGNED`) | R (basic) | - | - | - | R (limited) | R |
| Authorized Relatives / Guardians | - | CRUD (`OWN`) | RU (`ALL`) | R (`ASSIGNED`) | - | - | - | - | - | - | - | - | - | - | - |
| Org Structure (Dept/Room/Equip/Catalog) | R (`PUBLIC`) | R (`PUBLIC`) | R | R | R | R | R | R | R | R | RU (room/equip) | R | R (`DEPT`) | CRUD (`ALL`) | R |
| Staff Profile / License | R (public) | R (public) | R (basic) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`ALL`) | CRUD (`ALL`) | R (`DEPT`) | CRUD (`ALL`) | R |
| Shifts / Assignments / Capacity | R (public) | R (slots) | R | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | CRUD (`ALL`) | R (`ALL`) | R (`DEPT`) | CRUD (`ALL`) | RU |
| Appointments & Slot Holds | - | CRUX (`OWN`) | CRUX (`ALL`) | R (`ASSIGNED`) | - | - | - | - | - | - | RU (disrupt) | - | R (`DEPT`) | R (`ALL`) | UX (expire/no-show) |
| Walk-in & Check-in | - | - | C (`ALL`) | - | - | - | - | - | - | - | - | - | R (`DEPT`) | - | - |
| Queue Tickets | - | R (`OWN`) | CRU (`ALL`) | RU (`DEPT`) | RU (`DEPT`) | RU (`DEPT`) | RU (`DEPT`) | R (`DEPT`) | RU (`DEPT`) | RU (`DEPT`) | RU (`ALL`) | - | R (`DEPT`) | R (`ALL`) | RU |
| Queue Clinical Priority | - | - | - | U (`ASSIGNED`) | U (`ASSIGNED`)* | - | - | - | - | - | - | - | - | - | - |
| Patient Visit & Encounter | - | R (`OWN`) | C (visit only) | CRU (`ASSIGNED`) | RU (vitals) | R (limited) | R (limited) | R (limited) | - | - | - | - | R (ops only) | - | RU (status) |
| Vital Signs & Initial Assessment | - | R (`OWN`) | - | RU (`ASSIGNED`) | CRU (`ASSIGNED`) | - | - | - | - | - | - | - | - | - | - |
| Medical Record / Diagnosis / Plan | - | R (released) | - | CRU (`ASSIGNED`) | R (`ASSIGNED`) | - | - | R (`ASSIGNED`) | - | - | - | - | - | - | - |
| Clinical Service Request | - | R (`OWN`) | - | CRX (`ASSIGNED`) | R (`ASSIGNED`) | R (`DEPT`) | R (`DEPT`) | R (`DEPT`) | - | - | - | - | - | - | - |
| Lab Specimen & Test Result | - | R (`RELEASED`) | - | R (`ASSIGNED`) | C (sample*) | CRU (`DEPT`) | - | RUA (`DEPT`) | - | - | - | - | - | - | - |
| Radiology Order & Report | - | R (`RELEASED`) | - | R (`ASSIGNED`) | - | - | CRU (`DEPT`) | RUA (`DEPT`) | - | - | - | - | - | - | - |
| Prescription | - | R (`OWN`) | - | CRUA (`ASSIGNED`) | R (`ASSIGNED`) | - | - | - | R (`ALL`) | - | - | - | - | - | - |
| Pharmacy Inventory & Dispense | - | R (`OWN`) | - | - | - | - | - | - | CRU (`ALL`) | - | - | - | - | R (audit) | U (expire) |
| Charge Item & Invoice | - | R (`OWN`) | - | - | - | - | - | - | C (med fee) | CRU (`ALL`) | - | - | R (ops) | R (`ALL`) | C (event) |
| Payment & Cashier Shift | - | R (`OWN`) | - | - | - | - | - | - | - | CRUA (`OWN`) | - | - | R (ops) | R (`ALL`) | U (reconcile) |
| Refund | - | R (`OWN`) | - | - | - | - | - | - | - | C (request) | - | - | A (`DEPT`)* | A (`ALL`)* | - |
| Workflow Task Execution | - | R (`OWN`) | U (reception) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (`ASSIGNED`) | U (reassign) | - | U (escalate) | R (`ALL`) | CRU (orch) |
| Workflow Authorized Skip | - | - | - | A (clinical)* | - | - | - | - | - | - | - | - | A (ops)* | - | - |
| Attendance / Leave / Overtime | - | - | - | CR (`OWN`) | CR (`OWN`) | CR (`OWN`) | CR (`OWN`) | CR (`OWN`) | CR (`OWN`) | CR (`OWN`) | R (`ALL`) | CRUD (`ALL`) | A (`DEPT`) | A (`ALL`) | - |
| Payroll & Payslip | - | - | - | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | R (`OWN`) | - | CRU (`ALL`) | - | A (`ALL`)* | - |
| Incidents (Ops / HR / Workflow) | - | C (feedback) | C | C | C | C | C | C | C | C | CRU (ops) | CRU (HR) | RU (`DEPT`) | CRUD (`ALL`) | C |
| Audit Logs | - | - | - | - | - | - | - | - | - | - | - | R (HR) | R (`DEPT`) | R (`ALL`) | C |
| System & Business Rule Policies | - | - | - | - | - | - | - | - | - | - | R | R | R | CRUD (`ALL`)* | R |

## 2. Explicit Denies (Non-Negotiable Separation of Duties)
- `PATIENT` cannot modify queue priority, medical records, prices, or access another patient's record without active guardianship/authorization.
- `RECEPTIONIST` cannot edit diagnosis, medical records, lab results, or prescriptions.
- `DOCTOR` cannot edit payment transactions, refunds, or payroll.
- `PHARMACIST` cannot alter a signed prescription's drug or dosage.
- `STAFF_COORDINATOR` cannot grant Admin roles, modify payroll, read unrelated medical records, or approve refunds.
- `DEPARTMENT_MANAGER` does not get blanket read access to all patient medical records in their department.
- `ADMIN` cannot arbitrarily alter confirmed clinical records, diagnoses, prescriptions, or diagnostic results.
- `SYSTEM` never authenticates as `ADMIN`; it uses dedicated OAuth2 client-credentials service accounts.
