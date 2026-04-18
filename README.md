# Loan Approval System

This is a Spring Boot based backend application developed for software developer internship assignment. The system manages the loan application lifecycle, from submission to final approval or rejection.

## Project Overview
The system automates the loan approval process by validating customer data, checking age constraints, and generating an annuity payment schedule.

### Core Functionality
* **Loan Application Submission**: Customers can submit applications with mandatory fields: name, personal code, loan amount, period, interest margin. (Euribor is managed via database, thus the customer cannot submit this value).
* **Automated Age Validation**: Applications from customers over a specific age (default: 70 years old) are automatically rejected.
* **Payment Schedule Generation**: Automatically generates an annuity-based schedule for each successful application.
* **Loan Review**: An administrative interface allows for reviewing applications and manually approving or rejecting them.
* **Error Handling**: Global error handling using `@RestControllerAdvice`, distinguishing between business logic (validation) and technical errors.

## Dynamic Configurations
The system is designed to be flexible. The following parameters are managed via the database (`system_configuration` table), allowing changes without restarting the application:

| Parameter | Description |
| :--- | :--- |
| **MAX_AGE_LIMIT** | The age limit for automatic rejection (current setting in database/default: 70). |
| **MAX_LOAN_AMOUNT** | The maximum allowed loan amount (current setting: 999 999 999). |
| **EURIBOR_6M** | The current 6-month Euribor rate used in calculations (current setting: 3,9% / hardcoded default: 3,5%). |


## Technical Stack
* **Java 21 / Spring Boot 4.0.5**
* **PostgreSQL** for data persistence
* **Liquibase** for database migrations
* **Docker & Docker Compose** for containerization
* **OpenAPI 3 (Swagger)** for API documentation

## Getting Started

### Prerequisites
* Docker and Docker Compose installed.

### Running the Application
To start the entire stack (Application, Database, and UI):
```bash
docker compose up
```

## User Interface (UI) Access
The application includes a simple frontend for testing the full process:

* **Customer View (Apply for Loan)**: `http://localhost:8080/index.html`
* **Admin View (Review & Approve)**: `http://localhost:8080/admin.html`

### API Documentation
Explore and test the API endpoints directly via Swagger UI:
`http://localhost:8080/swagger-ui.html`

## Author
**Mai-Liis Palginõmm**

## AI Contribution Disclosure
Developed with Google Gemini (LLM) support in system architecture, complex business logic (annuity calculations), and frontend structure. Gemini also assisted in error handling, technical documentation, and Docker containerization.
