# Personal Task / To-Do Manager (Java + MySQL)

A console-based Task Management application built with **Java (JDK 21)**, **JDBC**, and **MySQL**, engineered using a **3-Layer Architecture** and the **DAO (Data Access Object)** design pattern.

---

## Key Features
- **Full CRUD Operations:** Create, view all, search by ID, update, mark complete, and delete tasks persisted in MySQL.
- **Smart Filtering:** Filter tasks dynamically by status (`PENDING`, `COMPLETED`, `OVERDUE`) or priority (`HIGH`, `MEDIUM`, `LOW`).
- **SQL Injection Protection:** Uses parameterized `PreparedStatement` queries for all database interactions.
- **Custom Exception Handling:** Gracefully handles invalid user inputs (`InvalidTaskInputException`) and missing database records (`TaskNotFoundException`) without crashing.
- **Singleton Connection Management:** Reuses a single shared JDBC `Connection` loaded externally from `config.properties`.

---

## Architecture & OOP Design

```text
┌─────────────────────────┐
│   Presentation Layer    │  Main.java (Console UI & Input Parsing)
└────────────┬────────────┘
             ▼
┌─────────────────────────┐
│  Business Logic Layer   │  managers/TaskManager.java (Validation & Workflows)
└────────────┬────────────┘
             ▼
┌─────────────────────────┐
│    Data Access Layer    │  data/TaskDAO.java (Interface) ──► TaskDAOImpl.java (JDBC)
└────────────┬────────────┘
             ▼
┌─────────────────────────┐
│     MySQL Database      │  task_manager_db (tasks table)
└─────────────────────────┘
```

### Project Structure
```text
TASK-MANAGER/
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── src/
│   ├── data/
│   │   ├── DBConnection.java
│   │   ├── TaskDAO.java
│   │   └── TaskDAOImpl.java
│   ├── exceptions/
│   │   ├── InvalidTaskInputException.java
│   │   └── TaskNotFoundException.java
│   ├── managers/
│   │   └── TaskManager.java
│   ├── models/
│   │   ├── Priority.java
│   │   ├── Status.java
│   │   └── Task.java
│   └── Main.java
├── .gitignore
├── config.properties.example
├── README.md
└── schema.sql
```

---

## Setup & Installation

### 1. Prerequisites
- **JDK 21** (or higher)
- **MySQL Server 8.0+**
- **MySQL Connector/J** (`.jar` placed inside `lib/`)

### 2. Database Setup
Run `schema.sql` in MySQL Workbench or your MySQL CLI to create the `task_manager_db` database and `tasks` table.

### 3. Configure Credentials
Copy `config.properties.example` to `config.properties` in the project root and add your local MySQL credentials:
```properties
db.url=jdbc:mysql://localhost:3306/task_manager_db
db.user=root
db.password=your_mysql_password
```

### 4. Run the Application
1. Open the project in IntelliJ IDEA and mark `src/` as **Sources Root**.
2. Add `lib/mysql-connector-j-*.jar` as a project library.
3. Run `src/Main.java`.
