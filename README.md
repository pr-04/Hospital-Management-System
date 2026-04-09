# Hospital Management System (HMS)

A professional, modular Hospital Management System built with **Java (Swing GUI)** and **PostgreSQL**. This application provides a comprehensive suite for managing patients, doctors, appointments, and billing with a modern Dark Mode interface.

## ✨ Key Features
- **Modern UI**: Dark-themed user interface using **FlatLaf**.
- **Secure Authentication**: SHA-256 hashed password protection.
- **Patient Management**: Complete CRUD (Create, Read, Update, Delete) operations.
- **Doctor Management**: Categorization by specialization and salary tracking.
- **Appointment System**: Conflict-detection scheduling with colored status tracking.
- **Billing & Revenue**: Generate invoices, track outstanding dues, and view total revenue.
- **Auto-Initialization**: Database schema and sample data are automatically set up on first run.

## 🛠 Tech Stack
- **Language**: Core Java
- **Database**: PostgreSQL
- **GUI Library**: Java Swing with FlatLaf
- **JDBC**: PostgreSQL Driver

## 🚀 How to Run

### Prerequisites
1. **Java JDK**: 11 or higher installed.
2. **PostgreSQL**: Installed and running (set credentials in `config.properties`).
3. **Database**: Create a database named `hospital_db`.

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/pr-04/Hospital-Management-System.git
   ```
2. Open `config.properties` and update your PostgreSQL `db.username` and `db.password`.
3. Double-click `compile_and_run.bat` (on Windows) or run it from the terminal.

## 🔑 Default Credentials
- **Username**: `admin`
- **Password**: `admin123`

## 📂 Project Structure
- `src/main/java/com/hospital/`: Main source code.
  - `auth/`: Login and security logic.
  - `dao/`: JDBC Database Access Objects.
  - `db/`: Connection manager and auto-initializer.
  - `gui/`: Swing components and window layouts.
  - `model/`: Entity classes (POJOs).
  - `service/`: Business logic layer.
- `sql/`: Schema and sample data scripts.
- `lib/`: External JAR dependencies.
- `config.properties`: Database configuration.
