-- ============================================================
-- Hospital Management System -- sample_data.sql (PostgreSQL)
-- Run AFTER schema.sql
-- Default admin login:  username=admin  password=admin123
-- SHA-256("admin123") = 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- ============================================================

INSERT INTO admin_users (username, password, role)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN')
ON CONFLICT (username) DO UPDATE SET password = EXCLUDED.password;

INSERT INTO doctor (id, name, specialization, phone, email, salary) VALUES
(1, 'Dr. Priya Sharma',  'Cardiology',  '9876543210', 'priya@hospital.com',  150000.00),
(2, 'Dr. Ramesh Kumar',  'Neurology',   '9876543211', 'ramesh@hospital.com', 140000.00),
(3, 'Dr. Anita Singh',   'Orthopedics', '9876543212', 'anita@hospital.com',  130000.00),
(4, 'Dr. Vikram Patel',  'Dermatology', '9876543213', 'vikram@hospital.com', 120000.00)
ON CONFLICT (id) DO NOTHING;

INSERT INTO patient (id, name, age, gender, phone, address, blood_group) VALUES
(1, 'Arjun Mehta',  30, 'Male',   '9000000001', 'Delhi',   'O+'),
(2, 'Sunita Rao',   45, 'Female', '9000000002', 'Mumbai',  'A+'),
(3, 'Karan Joshi',  25, 'Male',   '9000000003', 'Pune',    'B+'),
(4, 'Meena Gupta',  60, 'Female', '9000000004', 'Chennai', 'AB-')
ON CONFLICT (id) DO NOTHING;

INSERT INTO appointment (id, patient_id, doctor_id, appt_date, appt_time, status, notes) VALUES
(1, 1, 1, '2026-04-10', '10:00:00', 'Scheduled',  'Routine check-up'),
(2, 2, 2, '2026-04-10', '11:00:00', 'Scheduled',  'Headache follow-up'),
(3, 3, 3, '2026-04-11', '09:30:00', 'Completed',  'Knee pain'),
(4, 4, 4, '2026-04-11', '14:00:00', 'Cancelled',  'Skin rash')
ON CONFLICT (id) DO NOTHING;

INSERT INTO bill (id, patient_id, appointment_id, total_amount, paid, bill_date) VALUES
(1, 1, 1, 500.00, FALSE, '2026-04-10'),
(2, 2, 2, 750.00, TRUE,  '2026-04-10'),
(3, 3, 3, 600.00, TRUE,  '2026-04-11'),
(4, 4, 4, 300.00, FALSE, '2026-04-11')
ON CONFLICT (id) DO NOTHING;

-- Reset sequences so next INSERT auto-increments correctly
SELECT setval('doctor_id_seq',      (SELECT MAX(id) FROM doctor));
SELECT setval('patient_id_seq',     (SELECT MAX(id) FROM patient));
SELECT setval('appointment_id_seq', (SELECT MAX(id) FROM appointment));
SELECT setval('bill_id_seq',        (SELECT MAX(id) FROM bill));
