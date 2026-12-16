# Law Office — Law Firm Case Management System

A desktop application for managing a law firm end to end: clients, cases, court sessions, opponents, documents, fees, reports and statistics — with user accounts, an activity log and database backup, in Arabic and English.

Built with **Java Swing** (FlatLaf look & feel) on top of an **Oracle Database** backend.

## Features

- **Dashboard** — overview of the office at a glance
- **Clients, Cases, Sessions, Opponents** — full create / read / update / delete with search
- **Documents archive** — case documents kept organized in one place
- **Fees** — tracking of case fees and payments
- **Reports & Statistics** — summaries and charts over the office data
- **Users & login** — account-based sign-in with self-registration and password change
- **Activity log** — a record of actions taken inside the system
- **Backup** — export a backup of the database from inside the app
- **Arabic / English** interface with RTL support, plus **light / dark** themes

## Project structure

```
java/        Application source code (19 Java files)
sql/         Oracle scripts: user creation + full schema
libraries/   flatlaf.jar (UI) and ojdbc8.jar (Oracle JDBC driver)
```

## Requirements

- JDK 8 or newer
- Oracle Database XE with the `XEPDB1` pluggable database
- The two jars in `libraries/` on the classpath

## Setup

1. In Oracle SQL Developer (connected as SYSDBA to `XEPDB1`), run `sql/create_law_office_user.sql` to create the application user.
2. Connect as that user and run `sql/law_office_oracle.sql` to create the tables and seed data.
3. Add `libraries/flatlaf.jar` and `libraries/ojdbc8.jar` to the project libraries.
4. Run `LoginScreen.java` — it is the application entry point.

The connection settings live in `java/DBConnection.java` (default: `jdbc:oracle:thin:@localhost:1521/XEPDB1`).

## Tech stack

| Layer | Technology |
|---|---|
| UI | Java Swing + FlatLaf |
| Database | Oracle Database XE |
| Connectivity | JDBC (ojdbc8) |
| Languages | Arabic (RTL) / English |
