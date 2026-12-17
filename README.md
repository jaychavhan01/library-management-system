# Library Management System (Full-Stack Web Application)

A full-stack web-based Library Management System built with **Java 21**, **Spring Boot**, **Spring Security**, **Spring Data JPA (Hibernate)**, **MySQL**, and a responsive **HTML/CSS/JavaScript** frontend.

This project evolved from a console-based Core Java OOP application into a layered, role-secured RESTful web platform with automated fine calculation, transactional integrity, and unit test coverage.

---

## Features

- **Authentication & Role-Based Access Control (RBAC)**
  - Session-based login and logout powered by **Spring Security** (`JSESSIONID`) and **BCrypt** password hashing.
  - Strict role separation between **ADMIN** and **MEMBER** accounts.
  - Automatic default Admin account seeding on initial startup.
- **Admin Dashboard**
  - Live summary statistics: total books, registered members, and active book issues.
  - Full CRUD inventory management (add, edit, search, and delete books with duplicate-ISBN and active-issue safeguards).
  - Member management: view registered members and activate/deactivate accounts.
  - Transaction oversight: view all borrow/return records and mark books as returned.
- **Member Portal**
  - Browse and search the book catalog by title, author, or category.
  - Borrow books with automatic stock decrement and 14-day due date assignment.
  - View personal borrow history, due dates, return status, and fines.
  - Return borrowed books with automatic copy restoration.
- **Automated Fine Calculation & Transactions**
  - `@Transactional` issue and return workflows prevent partial updates and duplicate active borrows.
  - Overdue returns automatically calculate fines at **₹5.00/day**.
- **Testing & Validation**
  - Input validation via Jakarta Bean Validation (`@Valid`) and centralized error handling with `@RestControllerAdvice`.
  - Unit and integration tests written with **JUnit 5** and **Mockito** (configured with Mockito as an explicit Java agent in Maven).

---

## Tech Stack

| Layer | Technologies |
|-------|--------------|
| **Backend** | Java 21, Spring Boot 4.2.0, Spring Security, Spring Data JPA, Hibernate, Maven |
| **Database** | MySQL 8 |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (Fetch API) |
| **Testing** | JUnit 5, Mockito, Postman |

---

## Project Structure

```text
library-management-web/
├── src/
│   ├── main/
│   │   ├── java/com/jay/library/
│   │   │   ├── config/          # Security & Admin seeder configuration
│   │   │   ├── controller/      # REST API controllers (Auth, Book, Transaction, Admin)
│   │   │   ├── dto/             # Request/Response Data Transfer Objects
│   │   │   ├── entity/          # JPA entities (User, Book, BookTransaction, Role, Status)
│   │   │   ├── exception/       # Custom exceptions & GlobalExceptionHandler
│   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   ├── security/        # CustomUserDetailsService
│   │   │   ├── service/         # Business logic layer
│   │   │   └── LibraryManagementWebApplication.java
│   │   └── resources/
│   │       ├── static/          # Frontend (HTML, CSS, JS)
│   │       └── application.properties
│   └── test/
│       └── java/com/jay/library/
│           └── service/         # Unit tests (BookServiceTest, TransactionServiceTest)
└── pom.xml
Getting StartedPrerequisitesJava 21MavenMySQL 8Setup & RunClone the repositoryBashgit clone [https://github.com/YOUR_USERNAME/library-management-system.git](https://github.com/YOUR_USERNAME/library-management-system.git)
cd library-management-system
Create the MySQL databaseSQLCREATE DATABASE library_management_db;
Configure database credentialsUpdate src/main/resources/application.properties with your MySQL username and password:Propertiesspring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
(Tip: Keep real credentials in an ignored application-local.properties file or environment variables before pushing to GitHub.)Run the applicationFrom Eclipse: Right-click LibraryManagementWebApplication.java → Run As → Java Application.Or via Maven:Bashmvn spring-boot:run
Access the appOpen http://localhost:8080 in your browser.Default Admin Credentials (seeded on startup):Email: admin@library.comPassword: admin123Running TestsRun all unit and context tests via Maven:Bashmvn test
API EndpointsMethodEndpointAccessDescriptionPOST/api/auth/registerPublicRegister a new member accountPOST/api/auth/loginPublicAuthenticate user and start sessionPOST/api/auth/logoutAuthenticatedInvalidate session and log outGET/api/auth/meAuthenticatedGet currently logged-in user detailsGET/api/booksAuthenticatedList all booksGET/api/books/search?q=AuthenticatedSearch books by title, author, or categoryGET/api/books/{id}AuthenticatedGet book details by IDPOST/api/booksADMINAdd a new bookPUT/api/books/{id}ADMINUpdate an existing bookDELETE/api/books/{id}ADMINDelete a book (if no copies are issued)POST/api/transactions/issueAuthenticatedIssue a book (14-day loan)POST/api/transactions/return/{id}AuthenticatedReturn a book and calculate overdue fineGET/api/transactions/myAuthenticatedView logged-in member's borrow historyGET/api/admin/statsADMINView dashboard summary countsGET/api/admin/membersADMINList all registered membersPATCH/api/admin/members/{id}/toggle-statusADMINActivate or deactivate a member accountGET/api/admin/transactionsADMINView all library transactionsAuthorJay ChavhanGitHub: Your GitHub ProfileLinkedIn: Your LinkedIn Profile# Library Management System (Full-Stack Web Application)

A full-stack web-based Library Management System built with **Java 21**, **Spring Boot**, **Spring Security**, **Spring Data JPA (Hibernate)**, **MySQL**, and a responsive **HTML/CSS/JavaScript** frontend.

This project evolved from a console-based Core Java OOP application into a layered, role-secured RESTful web platform with automated fine calculation, transactional integrity, and unit test coverage.

---

## Features

- **Authentication & Role-Based Access Control (RBAC)**
  - Session-based login and logout powered by **Spring Security** (`JSESSIONID`) and **BCrypt** password hashing.
  - Strict role separation between **ADMIN** and **MEMBER** accounts.
  - Automatic default Admin account seeding on initial startup.
- **Admin Dashboard**
  - Live summary statistics: total books, registered members, and active book issues.
  - Full CRUD inventory management (add, edit, search, and delete books with duplicate-ISBN and active-issue safeguards).
  - Member management: view registered members and activate/deactivate accounts.
  - Transaction oversight: view all borrow/return records and mark books as returned.
- **Member Portal**
  - Browse and search the book catalog by title, author, or category.
  - Borrow books with automatic stock decrement and 14-day due date assignment.
  - View personal borrow history, due dates, return status, and fines.
  - Return borrowed books with automatic copy restoration.
- **Automated Fine Calculation & Transactions**
  - `@Transactional` issue and return workflows prevent partial updates and duplicate active borrows.
  - Overdue returns automatically calculate fines at **₹5.00/day**.
- **Testing & Validation**
  - Input validation via Jakarta Bean Validation (`@Valid`) and centralized error handling with `@RestControllerAdvice`.
  - Unit and integration tests written with **JUnit 5** and **Mockito** (configured with Mockito as an explicit Java agent in Maven).

---

## Tech Stack

| Layer | Technologies |
|-------|--------------|
| **Backend** | Java 21, Spring Boot 4.2.0, Spring Security, Spring Data JPA, Hibernate, Maven |
| **Database** | MySQL 8 |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (Fetch API) |
| **Testing** | JUnit 5, Mockito, Postman |

---

## Project Structure

```text
library-management-web/
├── src/
│   ├── main/
│   │   ├── java/com/jay/library/
│   │   │   ├── config/          # Security & Admin seeder configuration
│   │   │   ├── controller/      # REST API controllers (Auth, Book, Transaction, Admin)
│   │   │   ├── dto/             # Request/Response Data Transfer Objects
│   │   │   ├── entity/          # JPA entities (User, Book, BookTransaction, Role, Status)
│   │   │   ├── exception/       # Custom exceptions & GlobalExceptionHandler
│   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   ├── security/        # CustomUserDetailsService
│   │   │   ├── service/         # Business logic layer
│   │   │   └── LibraryManagementWebApplication.java
│   │   └── resources/
│   │       ├── static/          # Frontend (HTML, CSS, JS)
│   │       └── application.properties
│   └── test/
│       └── java/com/jay/library/
│           └── service/         # Unit tests (BookServiceTest, TransactionServiceTest)
└── pom.xml
Getting StartedPrerequisitesJava 21MavenMySQL 8Setup & RunClone the repositoryBashgit clone [https://github.com/YOUR_USERNAME/library-management-system.git](https://github.com/YOUR_USERNAME/library-management-system.git)
cd library-management-system
Create the MySQL databaseSQLCREATE DATABASE library_management_db;
Configure database credentialsUpdate src/main/resources/application.properties with your MySQL username and password:Propertiesspring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
(Tip: Keep real credentials in an ignored application-local.properties file or environment variables before pushing to GitHub.)Run the applicationFrom Eclipse: Right-click LibraryManagementWebApplication.java → Run As → Java Application.Or via Maven:Bashmvn spring-boot:run
Access the appOpen http://localhost:8080 in your browser.Default Admin Credentials (seeded on startup):Email: admin@library.comPassword: admin123Running TestsRun all unit and context tests via Maven:Bashmvn test
API EndpointsMethodEndpointAccessDescriptionPOST/api/auth/registerPublicRegister a new member accountPOST/api/auth/loginPublicAuthenticate user and start sessionPOST/api/auth/logoutAuthenticatedInvalidate session and log outGET/api/auth/meAuthenticatedGet currently logged-in user detailsGET/api/booksAuthenticatedList all booksGET/api/books/search?q=AuthenticatedSearch books by title, author, or categoryGET/api/books/{id}AuthenticatedGet book details by IDPOST/api/booksADMINAdd a new bookPUT/api/books/{id}ADMINUpdate an existing bookDELETE/api/books/{id}ADMINDelete a book (if no copies are issued)POST/api/transactions/issueAuthenticatedIssue a book (14-day loan)POST/api/transactions/return/{id}AuthenticatedReturn a book and calculate overdue fineGET/api/transactions/myAuthenticatedView logged-in member's borrow historyGET/api/admin/statsADMINView dashboard summary countsGET/api/admin/membersADMINList all registered membersPATCH/api/admin/members/{id}/toggle-statusADMINActivate or deactivate a member accountGET/api/admin/transactionsADMINView all library transactions
Author
Jay Chavhan
GitHub: https://github.com/jaychavhan01
LinkedIn: www.linkedin.com/in/jay-chavhan-748781291