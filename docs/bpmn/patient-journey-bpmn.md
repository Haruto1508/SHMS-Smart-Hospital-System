# SHMS — Patient Journey BPMN Process

This process diagram models the outpatient Patient Journey including dynamic branching, parallel diagnostics, and all key exception paths.

```mermaid
flowchart TD
    Start(["Start: Patient Needs Care"]) --> Entry{"Online or Walk-in?"}

    Entry -- "Online Booking" --> Hold["Hold Slot (TTL 5m)"]
    Hold --> HoldOk{"Confirmed before expiry?"}
    HoldOk -- "No / Expired" --> ReleaseSlot["Release Slot & Notify"] --> EndCancel(["End: Expired/Cancelled"])
    HoldOk -- "Yes" --> ApptConf["Appointment CONFIRMED + QR Code"]
    ApptConf --> Arrival{"Patient Arrives?"}
    Arrival -- "No (Past Grace Period)" --> NoShow["Job: Mark NO_SHOW & Release Capacity"] --> EndNoShow(["End: No-Show"])
    Arrival -- "Late" --> LateEval{"Within Grace or Capacity OK?"}
    LateEval -- "Reschedule" --> Hold
    LateEval -- "Accept" --> CheckIn["Reception Check-in"]
    Arrival -- "On Time / Early" --> CheckIn

    Entry -- "Walk-in" --> SearchPat["Search/Create Patient Profile"]
    SearchPat --> WalkCap{"Capacity Available?"}
    WalkCap -- "Emergency Sign" --> Emergency["Escalate Emergency Protocol"] --> EndTransfer(["End: TRANSFERRED"])
    WalkCap -- "Full" --> WaitList["Waiting List / Suggest Other Doctor"]
    WalkCap -- "Available" --> CheckIn

    CheckIn --> VisitInit["Create PatientVisit + Start WorkflowInstance + QueueTicket"]
    VisitInit --> NurseCheck["Nurse: Vital Signs & Initial Assessment"]
    NurseCheck --> QueueCall{"Patient Present?"}
    QueueCall -- "No" --> Missed["Mark MISSED (Recall <= 3)"]
    Missed --> RecallOk{"Returned?"}
    RecallOk -- "No" --> LeftEarly["Mark LEFT_WITHOUT_COMPLETION & Release"] --> EndLeft(["End: Left Early"])
    RecallOk -- "Yes" --> Consult["Doctor: Consultation & Prelim Diagnosis"]
    QueueCall -- "Yes" --> Consult

    Consult --> DocAbsent{"Doctor/Room Incident?"}
    DocAbsent -- "Yes" --> Incident["Create Incident & Reassign / Reschedule"]
    Incident --> Consult

    DocAbsent -- "No" --> NeedDiag{"Diagnostic Orders Needed?"}
    NeedDiag -- "No" --> FinalDx["Final Diagnosis & Treatment Plan"]

    NeedDiag -- "Yes" --> Refused{"Patient Refuses Service?"}
    Refused -- "Yes" --> RecordRefusal["Record Refusal + Doctor Re-evaluates"] --> FinalDx
    Refused -- "No" --> Prepay{"Payment Policy = PREPAY?"}
    Prepay -- "Yes" --> PayDiag["Collect Diagnostic Payment"]
    PayDiag --> PayDiagOk{"Payment Succeeded?"}
    PayDiagOk -- "No" --> HoldDiag["Block Order (DIAGNOSTIC_PAYMENT_REQUIRED)"]
    PayDiagOk -- "Yes" --> ParallelDiag["Parallel Execution: Lab / X-Ray / Ultrasound"]
    Prepay -- "No" --> ParallelDiag

    ParallelDiag --> EquipOk{"Specimen/Equipment OK?"}
    EquipOk -- "No" --> RepeatOrInc["Repeat Sample / Equipment Incident"] --> ParallelDiag
    EquipOk -- "Yes" --> VerifyRes["Diagnostic Reviewer: Verify & Release Result"]
    VerifyRes --> SameDay{"Result Ready Same Day?"}
    SameDay -- "No" --> FollowPend["Visit = FOLLOW_UP_PENDING & Notify Later"] --> EndFollow(["End: Awaiting Follow-up"])
    SameDay -- "Yes" --> DocReview["Doctor Review Results"]
    DocReview --> MoreDiag{"Additional Orders?"}
    MoreDiag -- "Yes" --> ParallelDiag
    MoreDiag -- "No" --> FinalDx

    FinalDx --> NeedRx{"Prescription Needed?"}
    NeedRx -- "No" --> FinalPay["Settle Remaining Charges"]
    NeedRx -- "Yes" --> SignRx["Doctor Signs Prescription"]
    SignRx --> PharmRev["Pharmacy Review & Reserve Batch Stock"]
    PharmRev --> StockOk{"Stock Valid & Sufficient?"}
    StockOk -- "Expired/Recalled/Out" --> AdjustRx["Shortage / Partial Dispense / Doctor Amend"]
    AdjustRx --> PharmPay["Billing & Payment for Medications"]
    StockOk -- "Yes" --> PharmPay
    PharmPay --> PharmPayOk{"Payment Succeeded?"}
    PharmPayOk -- "No" --> ReleaseStock["Release Stock Reservation on Timeout"] --> EndLeft
    PharmPayOk -- "Yes" --> Dispense["Pharmacist Dispenses & Updates Inventory"]
    Dispense --> MedRem["Notification: Medication Schedule & Reminders"]
    MedRem --> FinalPay

    FinalPay --> CloseVisit["Complete Visit (Clinical + Financial + Pharmacy + Ops)"]
    CloseVisit --> FollowUp{"Follow-up Scheduled?"}
    FollowUp -- "Yes" --> SchedFollow["Create Follow-up Request & Reminder"] --> EndOk(["End: COMPLETED"])
    FollowUp -- "No" --> EndOk
```

## Key BPMN Design Guarantees
- **Physical Presence Constraint**: Even when Lab, X-Ray, and Ultrasound tasks are simultaneously `READY`, the queue dispatcher prevents calling the same patient into two rooms simultaneously.
- **Background Parallelism**: Lab specimen analysis and radiology report review run concurrently without blocking other patient queues.
- **Authorized Skip Only**: Optional tasks can be marked `NOT_REQUIRED` by the engine or `SKIPPED` only via authorized command with reason + audit log.
