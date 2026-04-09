-- ============================================================
-- Hospital Management System -- schema.sql (PostgreSQL)
-- Run this file ONCE to create the database and all tables.
-- First create the DB manually:
--   CREATE DATABASE hospital_db;
-- Then run:  psql -U postgres -d hospital_db -f sql/schema.sql
-- ============================================================

-- ── Admin / Auth ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS admin_users (
    id       SERIAL       PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,        -- SHA-256 hex
    role     VARCHAR(10)  NOT NULL DEFAULT 'ADMIN'
                          CHECK (role IN ('ADMIN', 'DOCTOR'))
);

-- ── Doctor ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctor (
    id              SERIAL         PRIMARY KEY,
    name            VARCHAR(100)   NOT NULL,
    specialization  VARCHAR(100)   NOT NULL,
    phone           VARCHAR(15)    NOT NULL,
    email           VARCHAR(100),
    salary          NUMERIC(10,2)  DEFAULT 0.00
);

-- ── Patient ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS patient (
    id          SERIAL       PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    age         INT          NOT NULL,
    gender      VARCHAR(10)  NOT NULL CHECK (gender IN ('Male','Female','Other')),
    phone       VARCHAR(15)  NOT NULL,
    address     VARCHAR(255),
    blood_group VARCHAR(5)
);

-- ── Appointment ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS appointment (
    id          SERIAL       PRIMARY KEY,
    patient_id  INT          NOT NULL,
    doctor_id   INT          NOT NULL,
    appt_date   DATE         NOT NULL,
    appt_time   TIME         NOT NULL,
    status      VARCHAR(15)  NOT NULL DEFAULT 'Scheduled'
                             CHECK (status IN ('Scheduled','Completed','Cancelled')),
    notes       TEXT,
    FOREIGN KEY (patient_id) REFERENCES patient(id)  ON DELETE CASCADE,
    FOREIGN KEY (doctor_id)  REFERENCES doctor(id)   ON DELETE CASCADE
);

-- ── Billing ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS bill (
    id              SERIAL         PRIMARY KEY,
    patient_id      INT            NOT NULL,
    appointment_id  INT,
    total_amount    NUMERIC(10,2)  NOT NULL DEFAULT 0.00,
    paid            BOOLEAN        NOT NULL DEFAULT FALSE,
    bill_date       DATE           NOT NULL,
    FOREIGN KEY (patient_id)     REFERENCES patient(id)     ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointment(id) ON DELETE SET NULL
);
