# Concurrent Banking & Ledger Transaction Engine

A Java-based banking application built using Core Java, JDBC and MySQL. This project demonstrates secure transaction processing concepts, concurrent money transfers, double-entry bookkeeping and fraud velocity detection.

## Project Overview

The Concurrent Banking & Ledger Transaction Engine simulates essential banking operations while maintaining transaction consistency and account balance accuracy.

It uses JDBC transactions, MySQL row-level locking and Java multithreading to handle concurrent transfer requests.

## Key Features

- **Account Management:** Create accounts, view account details and update account holder names.
- **Deposit Operations:** Deposit money into active accounts.
- **Fund Transfers:** Transfer money between accounts with balance validation.
- **Double-Entry Ledger:** Record every successful transfer as one DEBIT and one CREDIT entry.
- **Transaction Management:** Use JDBC commit and rollback to maintain transaction consistency.
- **Concurrency Handling:** Simulate multiple simultaneous transfers using Java ExecutorService.
- **Deadlock Prevention:** Lock account rows in ascending account ID order.
- **Fraud Detection:** Flag the fourth or subsequent successful high-value transfer attempt when the sender has already made three qualifying transfers within a rolling 60-second window.
- **Transaction History:** View sent and received transactions.
- **CSV Statements:** Export account transaction history to CSV files.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Backend application |
| JDBC | Database connectivity |
| MySQL 8 | Relational database |
| Maven | Dependency and build management |
| SQL | Database queries and transactions |
| ExecutorService | Concurrent task execution |
| Git and GitHub | Version control and project hosting |
| VS Code | Development environment |

## Project Architecture

The application follows a layered architecture.

```text
ConcurrentBankingEngine
│
├── database/
│   └── schema.sql
│
├── src/main/java/com/banking/
│   │
│   ├── model/
│   │   ├── Account.java
│   │   ├── BankTransaction.java
│   │   └── TransferResult.java
│   │
│   ├── repository/
│   │   ├── AccountRepository.java
│   │   └── TransactionRepository.java
│   │
│   ├── service/
│   │   ├── AccountService.java
│   │   ├── TransactionService.java
│   │   └── ConcurrentTransferSimulator.java
│   │
│   ├── DBConnection.java
│   └── Main.java
│
├── pom.xml
├── README.md
└── .gitignore
```

## Double-Entry Ledger

Every successful transfer generates two ledger records.

For example, when Account 101 transfers ₹1,000 to Account 102:

| Account | Entry Type | Amount |
|---|---|---:|
| 101 | DEBIT | ₹1,000 |
| 102 | CREDIT | ₹1,000 |

The total debit and credit amounts must always match for each successful transaction.

## Concurrency Management

The application uses:

- Java ExecutorService to execute multiple transfer tasks concurrently.
- MySQL `SELECT ... FOR UPDATE` to lock account rows.
- Consistent account ID ordering when acquiring locks.
- JDBC transactions to commit or roll back related database operations together.

These mechanisms help prevent lost updates and overspending during concurrent transfers.

## Fraud Detection

The application implements a simple transaction velocity rule.

**Configuration:**
- High-value transfer threshold: ₹1,00,000 or more.
- Allowed successful high-value transfers: 3.
- Monitoring window: Rolling 60 seconds.
- Subsequent qualifying transfer: Blocked.

Blocked attempts are recorded in the transactions table with status `BLOCKED`, and an alert is saved in the fraud_alerts table.

Blocked transfers do not update account balances or create ledger entries.

## Database Design

The application uses four MySQL tables:

| Table | Responsibility |
|---|---|
| accounts | Account details and balances |
| transactions | Transfer records and status |
| ledger_entries | Debit and credit records |
| fraud_alerts | Suspicious transaction alerts |

The database uses InnoDB to support transactional operations and row-level locking.

## Installation and Setup

### Prerequisites

- JDK 25
- Apache Maven
- MySQL Server 8
- Visual Studio Code (or another Java IDE)

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Open the project

```bash
cd ConcurrentBankingEngine
```

### 3. Configure MySQL

Run the SQL script located at:

```text
database/schema.sql
```

This creates the banking_system database and its required tables.

### 4. Configure database credentials

Set the following environment variables in PowerShell:

```powershell
$env:BANKING_DB_URL = "jdbc:mysql://localhost:3306/banking_system"
$env:BANKING_DB_USER = "root"
$env:BANKING_DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

Replace the example password with your own MySQL password.

Never upload database passwords to GitHub.

### 5. Build the project

```bash
mvn clean compile
```

### 6. Run the application

```bash
mvn exec:java -Dexec.mainClass="com.banking.Main"
```

## Application Menu

```text
===== CONCURRENT BANKING & LEDGER ENGINE =====

1. Create Account
2. Check Account
3. Deposit Money
4. Transfer Money
5. Transaction History
6. Export CSV
7. Update Account Name
8. Concurrent Transfer Test
0. Exit
```

## Database Verification

Verify transaction records:

```sql
SELECT *
FROM banking_system.transactions
ORDER BY transaction_id DESC;
```

Verify ledger entries:

```sql
SELECT *
FROM banking_system.ledger_entries
ORDER BY entry_id DESC;
```

Verify fraud alerts:

```sql
SELECT *
FROM banking_system.fraud_alerts
ORDER BY alert_id DESC;
```

Verify debit and credit totals:

```sql
SELECT
    transaction_id,
    SUM(CASE WHEN entry_type = 'DEBIT'
        THEN amount ELSE 0 END) AS total_debit,
    SUM(CASE WHEN entry_type = 'CREDIT'
        THEN amount ELSE 0 END) AS total_credit
FROM banking_system.ledger_entries
GROUP BY transaction_id;
```

## Learning Outcomes

Through this project, I gained practical experience in:

- Java object-oriented programming.
- JDBC and MySQL integration.
- SQL transactions and database constraints.
- Transaction commit and rollback.
- Multithreading and concurrent task execution.
- Pessimistic locking and race-condition prevention.
- Double-entry bookkeeping.
- Basic fraud detection and transaction monitoring.
- File handling and CSV generation.
- Layered application architecture.

## Future Enhancements

- JUnit automated test coverage.
- REST API development using Spring Boot.
- User authentication and authorization.
- Transaction idempotency.
- Advanced fraud detection.
- Performance and load testing.
- Docker-based deployment.

## Disclaimer

This is an educational portfolio project intended to demonstrate Java and database engineering concepts. It is not production-ready banking software. Production deployment would require additional security, authentication, authorization, auditing, compliance, reconciliation and extensive testing.

---

**Developed as a Java backend and database engineering portfolio project.**