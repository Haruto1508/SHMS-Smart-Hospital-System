# SHMS — Frontend Sitemap (Monorepo Apps)

Frontend uses **React + TypeScript + Vite + Tailwind CSS + Shadcn UI + React Router + TanStack Query + Zustand + React Hook Form + Zod**, organized into 4 focused apps plus shared packages (`shared-ui`, `api-client`).

## 1. Public Website & Patient Portal (`frontend/patient-portal`)
- `/` — Public Homepage (hospital intro, specialties, featured doctors, announcements, quick booking CTA)
- `/doctors` & `/doctors/:id` — Doctor directory & public schedules
- `/services` — Service catalog & reference prices
- `/faq` & `/news` — Announcements, guides & FAQs
- `/login` / `/register` — Keycloak OIDC login / registration
- `/patient/dashboard` — Upcoming appointments, active visit status, medication reminders
- `/patient/book` — Guided online booking flow (specialty → service → doctor → slot hold → confirm → QR code)
- `/patient/appointments` — View, reschedule, cancel appointments & QR ticket
- `/patient/journey/:visitId` — Realtime Patient Journey timeline & next room to visit
- `/patient/records` — Released diagnoses, lab/radiology results & visit history
- `/patient/prescriptions` — Active/past prescriptions & medication reminder tracker
- `/patient/billing` — Invoices & payment history
- `/patient/profile` — Personal info, authorized relatives/guardians, notification preferences

## 2. Staff Portal (`frontend/staff-portal`) — Role-Based Routing
- `/reception` — Check-in (QR/Code/ID), walk-in registration, early/late arrivals, waiting list
- `/queue/manage` — Call, start, recall, mark missed, requeue, transfer tickets
- `/nurse/station` — Assigned patients, vital signs & initial assessment
- `/doctor/workspace` — Queue, Encounter EMR, history/allergies, prelim/final diagnosis, service requests, result review, prescription signing, discharge
- `/lab/workbench` — Sample collection, specimen tracking, result entry & repeat requests
- `/radiology/workbench` — Scan queue, image upload to MinIO, technical notes
- `/diagnostic/review` — Result verification, signature & amendments (`DIAGNOSTIC_REVIEWER`)
- `/pharmacy/workbench` — Signed prescriptions, batch/expiry/recall check, reservation, dispensing, stock intake/adjustment
- `/cashier/desk` — Charge items, invoice creation, payment collection, refunds, cashier shift closing
- `/coordinator/schedule` — Shift calendar (FullCalendar), assignments, conflict detection, doctor absence replacement, room/equipment incidents

## 3. Admin Portal (`frontend/admin-portal`)
- `/admin/dashboard` — Operational, financial, pharmacy & HR analytics (Recharts)
- `/admin/organization` — Departments, specialties, rooms, equipment, service catalog & prices
- `/admin/policies` — Configurable business rule policies & version history
- `/admin/staff` — Staff profiles, positions, licenses & accounts/roles
- `/admin/hr` — Contracts, attendance, leave approvals, overtime, payroll & payslips
- `/admin/incidents` — Operational, HR & workflow incident tracker (Kanban)
- `/admin/cms` — Homepage banners, news, FAQs & public doctor profiles
- `/admin/audit` — Audit log viewer

## 4. Public Queue Display (`frontend/queue-display`)
- `/display/:departmentId` — Full-screen realtime TV/kiosk board (SSE/WebSocket). **Shows ticket number, room & status ONLY — zero diagnoses or PII.**
