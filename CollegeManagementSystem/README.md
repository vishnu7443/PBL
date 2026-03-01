# Enterprise College Management System

> Java Swing + Oracle SQL + JDBC | Production-Grade MVP

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK | 11+ |
| Oracle Database | XE 21c / 19c |
| Maven | 3.8+ |
| Oracle JDBC Driver | ojdbc8.jar |

---

## Setup Steps

### 1. Place Oracle JDBC Driver
Download `ojdbc8.jar` from Oracle and copy it to:
```
lib/ojdbc8.jar
```

### 2. Configure Database
Edit `src/main/resources/db.properties`:
```properties
db.url=jdbc:oracle:thin:@localhost:1521:XE
db.username=your_username
db.password=your_password
```

### 3. Run SQL Schema
Open Oracle SQL Developer and run:
```
sql/schema.sql
```
This creates all tables, sequences, triggers, indexes, and seed data.

### 4. Build Project
```bash
mvn clean package
```

### 5. Run Application
```bash
java -jar target/CollegeManagementSystem-1.0.0.jar
```
Or from IDE: Run `com.college.Main`

---

## Default Login

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin@123 | ADMIN |

---

## Project Structure

```
src/main/java/com/college/
├── config/     → DB connection
├── exception/  → Custom exceptions
├── model/      → Entity POJOs
├── dao/        → JDBC data access
├── service/    → Business logic + transactions
├── util/       → Validation, hashing, PDF
└── ui/         → Swing frames & panels
```

---

## PDF Reports
Generated PDFs are saved to the `reports/` folder in the project root.
