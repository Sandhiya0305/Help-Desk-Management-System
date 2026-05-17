# Help Desk Management System

Console-based Java help desk application backed by MySQL.

## Setup

1. Install Java JDK 8+.
2. Install MySQL and create a database named `helpdeskdb`.
3. Create the tables used by the application:

```sql
CREATE DATABASE IF NOT EXISTS helpdeskdb;
USE helpdeskdb;

CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  fullname VARCHAR(255),
  username VARCHAR(255) UNIQUE,
  password VARCHAR(255),
  email VARCHAR(255),
  phone_number VARCHAR(50)
);

CREATE TABLE agents (
  agent_id INT AUTO_INCREMENT PRIMARY KEY,
  fullname VARCHAR(255),
  username VARCHAR(255) UNIQUE,
  password VARCHAR(255),
  email VARCHAR(255)
);

CREATE TABLE tickets (
  ticket_id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  description TEXT,
  ticket_number VARCHAR(50) UNIQUE,
  created_by INT,
  contact_number VARCHAR(50),
  email_id VARCHAR(255),
  state VARCHAR(50),
  priority VARCHAR(50),
  assigned_to INT,
  comments TEXT
);
```

4. Update the database connection in `src/HelpDeskSystem.java` if your MySQL username, password, host, or port are different.

## How To Run

From the project root, compile and run the sources:

```bash
javac -cp ".;lib/*" src/*.java
java -cp ".;src;lib/*" HelpDeskSystem
```

If you are using an IDE like VS Code or IntelliJ, make sure the MySQL JDBC driver is on the classpath before launching the program.

## Current Implementation

- `HelpDeskSystem` is the entry point and opens a JDBC connection using values loaded from `.env` or environment variables.
- The main menu supports user registration, user login, agent login, admin login, and exit.
- `User` handles user registration, authentication, and the user menu.
- Logged-in users can create tickets and view ticket status.
- `Ticket` stores ticket data, generates a ticket number, copies contact details from the user record, inserts tickets into MySQL, and reads ticket status.
- `Agent` handles agent creation, agent login, viewing assigned tickets, and updating ticket state, priority, and comments.
- `HelpDeskSystem.adminLogin()` accepts the hardcoded admin credentials `admin` / `adminpass`.
- Tickets are assigned to agents from the `agents` table when a ticket is created.

## Notes

- The project uses hashed passwords and loads database configuration from `.env` or environment variables.
- Ticket numbers are generated in code, and some ticket lookup/update paths depend on the current database schema.
- The code expects the MySQL JDBC driver to be available at runtime.
