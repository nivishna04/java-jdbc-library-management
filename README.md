# Library Management System (Java + JDBC + MySQL)

A command-line application that connects a Java frontend to a real MySQL database using JDBC.
Built for **Module 04: Java Database & JDBC**.

## Objectives covered
| Objective | Where |
|---|---|
| Database concepts, SQL, MySQL setup | `sql/schema.sql`, `sql/seed.sql` (3 tables, PK/FK, UNIQUE, CHECK) |
| JDBC architecture, connections, statements | `util/DBConnection.java`, `dao/*` |
| Prepared statements (SQL-injection safe) | every query with user input uses `PreparedStatement` |
| CRUD operations | `BookDAO`, `MemberDAO` |
| Transaction logic | `LoanService` (`setAutoCommit(false)`, `commit`, `rollback`, `SELECT ... FOR UPDATE`) |
| Java + MySQL Management System | `Main.java` CLI menu |

## Project structure
```
sql/            schema.sql, seed.sql
src/main/java/com/library/
  Main.java             CLI menu
  model/                Book, Member
  dao/                  BookDAO, MemberDAO
  service/              LoanService (transactions)
  util/                 DBConnection
src/main/resources/     db.properties.example
```

## Setup
1. Install JDK 17+, Maven, and MySQL 8.
2. Create the database:
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/seed.sql
   ```
3. Configure credentials:
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   # edit db.properties with your MySQL user and password
   ```
4. Run:
   ```bash
   mvn compile exec:java
   ```

## Features
- Add / list / search / update / delete books
- Add / list / delete members
- Issue a book: checks stock, decrements copies, and records the loan in **one transaction**
- Return a book: marks the loan returned and restores the copy in **one transaction**
- View active loans (JOIN query)

## Database schema
`books(id, title, author, isbn, copies_available)` · `members(id, name, email)` · `loans(id, book_id, member_id, issued_on, returned_on)`

## Screenshots
Add your terminal screenshots here (menu, issue book, rollback when no stock).
