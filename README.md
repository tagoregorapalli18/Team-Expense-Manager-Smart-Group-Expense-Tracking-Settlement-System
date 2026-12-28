# T# Team Expense Manager

A full-stack Java application for managing shared expenses among friends, teams, and groups. Users can create events, add members, record expenses, split costs, track balances, and manage settlements through a React frontend and Spring Boot REST API.

## Project Overview

Team Expense Manager simplifies shared expense management by providing a centralized platform to record group expenses and calculate how much each member owes or should receive.

The application uses a three-tier architecture with React, Spring Boot, and MySQL.

## Key Features

### Authentication and User Management
- User registration and login.
- JWT-based authentication using Spring Security.
- Password encryption using BCrypt.
- User profile management.
- Role-based user information.

### Event Management
- Create, view, update, and delete events.
- Add members to events.
- View event members.
- Remove members from events.

### Expense Management
- Create, view, update, and delete expenses.
- Assign expenses to event members.
- Categorize expenses.
- Validate expense and payer information.

### Expense Splitting
- Divide expenses equally among event members.
- Create custom expense splits.
- Validate split amounts against the original expense.
- Track individual member shares.

### Balance and Settlement Management
- Calculate individual and event balances.
- Identify members who owe money and members who should receive money.
- Generate settlement suggestions using a greedy settlement algorithm.
- Create, update, view, and delete settlements.

### Dashboard and Other Features
- Dashboard expense summaries.
- Email notifications for supported activities.
- REST API documentation through Swagger UI.
- Request validation and centralized exception handling.

## Technology Stack

### Backend
- Java 25
- Spring Boot 4.2.1
- Spring Security
- Spring Data JPA
- Hibernate
- Spring Validation
- Spring Mail
- JWT
- Maven

### Frontend
- React.js
- JavaScript
- HTML5
- CSS3
- Bootstrap
- Axios
- React Router
- Vite
- Lucide React

### Database
- MySQL 8.0.45

### Development Tools
- Eclipse IDE
- Visual Studio Code
- MySQL Workbench
- Postman
- Swagger UI
- Git and GitHub

## System Architecture

The application follows a three-tier architecture.

```text
                React Frontend
                      |
                Axios / REST APIs
                      |
              Spring Boot Backend
                      |
       --------------------------------
       |          |         |         |
   Controller  Service  Security  Validation
       |          |
       |       Repository
       |          |
       ------ MySQL Database
```

### Backend Layers

1. **Controller Layer:** Handles HTTP requests and API responses.
2. **Service Layer:** Implements application business logic.
3. **Repository Layer:** Performs database operations using Spring Data JPA.
4. **Entity Layer:** Represents database tables.
5. **DTO Layer:** Transfers request and response data.
6. **Security Layer:** Implements JWT authentication and access control.

## Database Design

The application uses nine main database tables.

| Table | Purpose |
|---|---|
| users | Stores user account details |
| events | Stores event information |
| event_members | Maps users to events |
| categories | Stores expense categories |
| expenses | Stores expense records |
| expense_splits | Stores individual expense shares |
| settlements | Stores settlement transactions |
| notifications | Stores user notifications |
| activity_logs | Stores activity records |

### Important Relationships

- One user can create multiple events.
- An event can contain multiple members.
- Users can participate in multiple events.
- An event can contain multiple expenses.
- Each expense can have multiple expense splits.
- Settlements connect paying and receiving users.

## Project Structure

```text
team-expense-manager/
|
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   |-- com/teamexpense/team_expense_manager/
|   |   |       |-- config/
|   |   |       |-- controller/
|   |   |       |-- dto/
|   |   |       |-- entity/
|   |   |       |-- exception/
|   |   |       |-- repository/
|   |   |       |-- security/
|   |   |       |-- service/
|   |   |       |-- TeamExpenseManagerApplication.java
|   |   |
|   |   |-- resources/
|   |
|   |-- test/
|
|-- frontend/
|   |-- src/
|   |   |-- components/
|   |   |-- pages/
|   |   |-- services/
|   |   |-- App.jsx
|   |   |-- App.css
|   |   |-- main.jsx
|   |
|   |-- package.json
|
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- README.md
```

## Installation and Setup

### Prerequisites

Install the following:

- JDK 25
- MySQL 8.0 or later
- Node.js and npm
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/rahulchimarla/-team-expense-manager.git
cd -team-expense-manager
```

### 2. Configure the Database

Create the MySQL database:

```sql
CREATE DATABASE team_expense_manager;
```

Configure your database connection in the backend application configuration.

Set the required environment variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
MAIL_USERNAME
MAIL_PASSWORD
```

Use your own local values. Never commit database passwords, email credentials, or JWT secrets to GitHub.

### 3. Run the Backend

From the project root directory:

```bash
mvnw.cmd spring-boot:run
```

Alternatively, use Maven:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
```

Configure the frontend API URL in a `.env` file:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Start the frontend:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

## API Documentation

The backend provides RESTful APIs for user, event, expense, balance, and settlement operations.

**Base URL**

```text
http://localhost:8080/api
```

**Swagger UI**

```text
http://localhost:8080/swagger-ui/index.html
```

### Authentication

Protected API endpoints use JWT Bearer authentication.

1. Register a user.
2. Log in to receive an authentication token.
3. Copy the JWT token.
4. Open Swagger UI or Postman.
5. Provide the token using Bearer authentication.
6. Access the protected endpoints.

## Testing Tools

- Postman – REST API testing.
- MySQL Workbench – Database verification.
- Swagger UI – API exploration and testing.
- Browser – Frontend functionality testing.

## Future Enhancements

- Docker containerization.
- Cloud deployment.
- PDF expense reports.
- Advanced dashboard analytics.
- Enhanced notification system.
- Additional filtering and pagination.

## Developer

**Rahul Chimarla**

Java Full Stack Developer

**Technologies:** Java | Spring Boot | React | MySQL

**GitHub:** https://github.com/rahulchimarla

---

*Team Expense Manager – A Java Full Stack Development Project.*
