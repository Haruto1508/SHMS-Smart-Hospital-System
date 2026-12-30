-- SHMS Modular Monolith Development Sample Seed Data (Idempotent)
-- Target: single database shms_db with 14 isolated module schemas.
-- Run after shms-app has started once and ModularFlywayConfig has migrated all schemas:
--   Get-Content "scripts\seed\seed-modular-dev-data.sql" -Raw | docker exec -i shms-postgres psql -v ON_ERROR_STOP=1 -U postgres -d shms_db

SET search_path TO organization;
INSERT INTO rooms (id, department_id, room_number, room_type, floor, status) VALUES
    ('80000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', 'IM-101', 'CONSULTATION', '1', 'AVAILABLE'),
    ('80000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', 'PED-201', 'CONSULTATION', '2', 'AVAILABLE'),
    ('80000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000003', 'ENT-202', 'CONSULTATION', '2', 'AVAILABLE'),
    ('80000000-0000-0000-0000-000000000004', '30000000-0000-0000-0000-000000000005', 'LAB-101', 'LABORATORY', '1', 'AVAILABLE'),
    ('80000000-0000-0000-0000-000000000005', '30000000-0000-0000-0000-000000000006', 'RAD-102', 'RADIOLOGY', '1', 'AVAILABLE')
ON CONFLICT (room_number) DO NOTHING;

INSERT INTO staff_profiles (id, department_id, specialty_id, staff_code, full_name, position, license_number, active) VALUES
    ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 'DR-001', 'Dr. Tran Minh', 'DOCTOR', 'LIC-IM-001', TRUE),
    ('40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000002', 'DR-002', 'Dr. Nguyen Lan', 'DOCTOR', 'LIC-PED-002', TRUE),
    ('40000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000003', 'DR-003', 'Dr. Le Hoa', 'DOCTOR', 'LIC-ENT-003', TRUE)
ON CONFLICT (staff_code) DO NOTHING;

SET search_path TO appointment;
INSERT INTO appointment_slots (id, doctor_id, department_id, service_id, room_id, start_at, end_at, total_capacity, booked_count, held_count, status) VALUES
    ('70000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', '80000000-0000-0000-0000-000000000001', NOW() + interval '1 day', NOW() + interval '1 day 30 minutes', 5, 0, 0, 'OPEN'),
    ('70000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', '80000000-0000-0000-0000-000000000001', NOW() + interval '2 days', NOW() + interval '2 days 30 minutes', 5, 0, 0, 'OPEN'),
    ('70000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000002', '80000000-0000-0000-0000-000000000002', NOW() + interval '1 day', NOW() + interval '1 day 30 minutes', 5, 0, 0, 'OPEN'),
    ('70000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000003', '50000000-0000-0000-0000-000000000001', '80000000-0000-0000-0000-000000000003', NOW() + interval '3 days', NOW() + interval '3 days 30 minutes', 5, 0, 0, 'OPEN')
ON CONFLICT (id) DO NOTHING;

SET search_path TO patient;
INSERT INTO patients (id, mrn, full_name, date_of_birth, gender, phone, email, identity_verified, status) VALUES
    ('90000000-0000-0000-0000-000000000001', 'MRN-20261230-DEMO0001', 'Nguyen Van An', '1990-05-15', 'MALE', '0901000001', 'an.nguyen@demo.local', TRUE, 'ACTIVE'),
    ('90000000-0000-0000-0000-000000000002', 'MRN-20261230-DEMO0002', 'Tran Thi Binh', '1994-09-20', 'FEMALE', '0901000002', 'binh.tran@demo.local', FALSE, 'ACTIVE')
ON CONFLICT (mrn) DO NOTHING;

SET search_path TO scheduling;
INSERT INTO working_shifts (id, department_id, room_id, shift_date, start_time, end_time, status) VALUES
    ('91000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '80000000-0000-0000-0000-000000000001', CURRENT_DATE + 1, '08:00', '12:00', 'DRAFT'),
    ('91000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', '80000000-0000-0000-0000-000000000002', CURRENT_DATE + 1, '13:00', '17:00', 'PUBLISHED')
ON CONFLICT (id) DO NOTHING;

SET search_path TO pharmacy;
INSERT INTO medications (id, code, name, unit, active) VALUES
    ('92000000-0000-0000-0000-000000000001', 'MED-PARA-500', 'Paracetamol 500mg (Demo)', 'TABLET', TRUE),
    ('92000000-0000-0000-0000-000000000002', 'MED-AMOX-500', 'Amoxicillin 500mg (Demo)', 'CAPSULE', TRUE)
ON CONFLICT (code) DO NOTHING;
INSERT INTO medication_batches (id, medication_id, batch_number, expiry_date, recalled, on_hand_qty, reserved_qty) VALUES
    ('92100000-0000-0000-0000-000000000001', '92000000-0000-0000-0000-000000000001', 'BATCH-2026-A1', CURRENT_DATE + 180, FALSE, 100, 0),
    ('92100000-0000-0000-0000-000000000002', '92000000-0000-0000-0000-000000000002', 'BATCH-2026-B1', CURRENT_DATE - 10, FALSE, 20, 0)
ON CONFLICT (medication_id, batch_number) DO NOTHING;

SET search_path TO billing;
INSERT INTO invoices (id, invoice_no, visit_id, patient_id, total_amount, paid_amount, currency, status) VALUES
    ('93000000-0000-0000-0000-000000000001', 'INV-20261230-001', '94000000-0000-0000-0000-000000000001', '90000000-0000-0000-0000-000000000001', 250000.0000, 0.0000, 'VND', 'UNPAID')
ON CONFLICT (invoice_no) DO NOTHING;

SET search_path TO clinical;
INSERT INTO patient_visits (id, patient_id, source, clinical_status, financial_status, pharmacy_status, operational_status) VALUES
    ('94000000-0000-0000-0000-000000000001', '90000000-0000-0000-0000-000000000001', 'WALK_IN', 'REGISTERED', 'PENDING', 'PENDING', 'OPEN')
ON CONFLICT (id) DO NOTHING;
INSERT INTO encounters (id, visit_id, doctor_id, department_id, status) VALUES
    ('94100000-0000-0000-0000-000000000001', '94000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', 'WAITING')
ON CONFLICT (id) DO NOTHING;

SET search_path TO diagnostic;
INSERT INTO diagnostic_orders (id, service_request_id, visit_id, patient_id, order_type, payment_policy, status) VALUES
    ('95000000-0000-0000-0000-000000000001', '95000000-0000-0000-0000-000000000099', '94000000-0000-0000-0000-000000000001', '90000000-0000-0000-0000-000000000001', 'LAB', 'POSTPAY', 'READY')
ON CONFLICT (service_request_id) DO NOTHING;
INSERT INTO diagnostic_results (id, order_id, result_version, status, summary, submitted_by) VALUES
    ('95100000-0000-0000-0000-000000000001', '95000000-0000-0000-0000-000000000001', 1, 'PENDING_VERIFICATION', 'CBC values within normal range (demo)', '40000000-0000-0000-0000-000000000001')
ON CONFLICT (order_id, result_version) DO NOTHING;

SET search_path TO hr;
INSERT INTO leave_requests (id, staff_id, start_date, end_date, reason, status) VALUES
    ('96000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', CURRENT_DATE + 7, CURRENT_DATE + 8, 'Family event (demo)', 'PENDING')
ON CONFLICT (id) DO NOTHING;
INSERT INTO payrolls (id, period_code, total_amount, currency, status) VALUES
    ('96100000-0000-0000-0000-000000000001', '2026-12', 120000000.0000, 'VND', 'DRAFT')
ON CONFLICT (period_code) DO NOTHING;

SET search_path TO cms;
INSERT INTO cms_contents (id, content_type, slug, title, body, published, published_at) VALUES
    ('97000000-0000-0000-0000-000000000001', 'NEWS', 'welcome-shms', 'Welcome to SHMS Smart Hospital', 'Digital outpatient care is live.', TRUE, NOW()),
    ('97000000-0000-0000-0000-000000000002', 'FAQ', 'how-to-book', 'How to book online?', 'Sign in via patient portal and select a slot.', FALSE, NULL)
ON CONFLICT (slug) DO NOTHING;

SET search_path TO reporting;
INSERT INTO daily_operational_stats (stat_date, appointments_booked, walk_ins_registered, visits_completed, no_shows) VALUES
    (CURRENT_DATE, 18, 7, 15, 1),
    (CURRENT_DATE - 1, 22, 9, 24, 2)
ON CONFLICT (stat_date) DO NOTHING;
