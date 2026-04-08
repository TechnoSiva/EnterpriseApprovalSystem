# Dynamic Business Workflow & Rule Engine System

This is a simple Spring Boot application that demonstrates a dynamic business workflow and rule engine system.

## Tech Stack
- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- MySQL 8.4
- Lombok
- REST APIs
- Maven

## Setup

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    ```

2.  **Configure the database:**
    Open `src/main/resources/application.properties` and update the following properties with your MySQL database credentials:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/workflow_db?createDatabaseIfNotExist=true
    spring.datasource.username=root
    spring.datasource.password=password
    ```

3.  **Run the application:**
    ```bash
    mvn spring-boot:run
    ```
    The application will start on port 8080.

## API Endpoints

### Workflows

-   **Create Workflow:**
    -   **POST** `/api/workflows`
    -   **Body:**
        ```json
        {
            "name": "Leave Approval",
            "stages": [
                {
                    "stageOrder": 1,
                    "role": "MANAGER"
                },
                {
                    "stageOrder": 2,
                    "role": "HR"
                }
            ]
        }
        ```

-   **Start Workflow Instance:**
    -   **POST** `/api/workflows/{workflowId}/start`

-   **Get Workflow Instance:**
    -   **GET** `/api/workflows/{instanceId}`

-   **Get All Workflows:**
    -   **GET** `/api/workflows`

### Approvals

-   **Approve/Reject Stage:**
    -   **POST** `/api/approvals`
    -   **Body:**
        ```json
        {
            "workflowInstanceId": 1,
            "userId": 1,
            "action": "APPROVE"
        }
        ```
    -   **Body with context for rule evaluation:**
        ```json
        {
            "approvalDto": {
                "workflowInstanceId": 2,
                "userId": 1,
                "action": "APPROVE"
            },
            "context": {
                "amount": 500
            }
        }
        ```

### Audit Logs

-   **Get All Logs:**
    -   **GET** `/api/audit`

-   **Get Logs by Username:**
    -   **GET** `/api/audit/{username}`

## Sample Data

The application is seeded with the following data on startup:

-   **Users:**
    -   Manager (role: MANAGER)
    -   HR (role: HR)
    -   Finance (role: FINANCE)

-   **Workflows:**
    -   Leave Approval (MANAGER -> HR)
    -   Expense Approval (MANAGER -> FINANCE)

-   **Rules:**
    -   A rule for the Expense Approval workflow that auto-approves if the amount is less than 1000.
