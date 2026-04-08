# Deep Dive: Dynamic Business Workflow & Rule Engine System

This document provides a detailed breakdown of the project's structure, explaining the purpose of each folder and file.

## 1. Project Philosophy: Layered Architecture

This project is built using a **Layered Architecture**, which is a standard and highly respected design pattern in software engineering. The main idea is to separate the code into distinct layers, where each layer has a specific responsibility.

This separation makes the application:
-   **Easier to understand:** You know exactly where to find certain types of code (e.g., database logic, API logic).
-   **Easier to maintain:** Changes in one layer (like switching the database) have minimal impact on other layers.
-   **More testable:** You can test each layer independently.

Our layers are:
1.  **Controller (API Layer):** The entry point for all external requests.
2.  **Service (Business Logic Layer):** The heart of the application where decisions are made.
3.  **Repository (Data Access Layer):** Handles all communication with the database.
4.  **Entity (Data Model Layer):** Defines the structure of our database tables.

---

## 2. Root Directory

At the top level of the project, you'll find a few key files:

-   `pom.xml`: **Project Object Model**. This is the central configuration file for Maven, our build tool. It defines the project's dependencies (like Spring Boot, Spring Data JPA, etc.), plugins, and how to build the final `.jar` file.
-   `README.md`: A general overview of the project, its purpose, and basic instructions on how to run it.
-   `interview.md`: A specialized guide to help you prepare for presenting this project in a job interview.
-   `deepdive.md`: This file! A detailed exploration of the codebase.
-   `src/`: This directory contains all the source code for the application.

---

## 3. The `src/main/java` Directory

This is where the entire Java source code for the application lives. It follows a standard package structure.

`com/example/workflow/`

This is the base package for our application. All other code is organized into sub-packages within this one.

### `WorkflowEngineApplication.java`

This is the main entry point of the application. It contains the `main` method and the `@SpringBootApplication` annotation. This annotation tells Spring Boot to automatically configure the application, scan for components (like controllers and services), and start the embedded web server (Tomcat).

### `config/`

This package holds configuration classes.

-   `DataSeeder.java`: This class implements `CommandLineRunner`, a special Spring Boot interface. The `run` method in this class is executed automatically *once* when the application starts up. Its purpose is to populate the database with initial sample data (Users, Workflows, and Rules) so that the application is immediately usable for testing and demonstration.

### `controller/`

This is the **API Layer**. These classes are responsible for defining the REST API endpoints and handling incoming HTTP requests. They act as the bridge between the outside world and the application's business logic.

-   `ApprovalController.java`: Defines the endpoint for submitting approvals (`POST /api/approvals`). It takes the approval request from the user, passes it to the `ApprovalService`, and returns the result.
-   `AuditLogController.java`: Defines the endpoint for retrieving audit logs (`GET /api/audit`).
-   `WorkflowController.java`: Defines endpoints for managing workflows, such as getting all workflows (`GET /api/workflows`) and starting a new workflow instance (`POST /api/workflows/{id}/start`).

### `dto/`

**Data Transfer Objects**. These are simple, plain Java objects (POJOs) whose only purpose is to carry data between different layers, especially between the `controller` and the client (like Postman or a frontend).

**Why use DTOs?** They provide a clean separation between your internal database model (`Entity`) and the data you expose to the outside world. This is great for security and flexibility.

-   `ApprovalRequest.java`: A special wrapper DTO that combines the `ApprovalDto` and the `context` map. This was created to solve the issue of binding complex JSON from a request body.
-   `ApprovalDto.java`, `WorkflowDto.java`, etc.: Each DTO corresponds to an `Entity` but typically contains only the data needed for a specific API response or request, without the extra database-related annotations.

### `entity/`

This is the **Data Model Layer**. These classes are Java representations of your database tables. They are annotated with `@Entity` from the Java Persistence API (JPA).

-   `User.java`: Represents the `users` table.
-   `Workflow.java`: Represents the `workflow` table.
-   `WorkflowStage.java`: Represents the `workflow_stage` table and has a many-to-one relationship with `Workflow`.
-   `WorkflowInstance.java`: Represents a single, running instance of a `Workflow`.
-   `Approval.java`: Represents an approval action taken by a `User` on a `WorkflowInstance`.
-   `Rule.java`: Represents a business rule associated with a `Workflow`.
-   `AuditLog.java`: Represents a single entry in the audit log.

### `repository/`

This is the **Data Access Layer**. These interfaces extend Spring Data JPA's `JpaRepository`. By doing this, Spring automatically provides a complete set of methods for performing CRUD (Create, Read, Update, Delete) operations on the corresponding `Entity`.

You don't have to write any SQL! Spring Data JPA generates it for you based on the method names.

-   `UserRepository.java`: For interacting with the `users` table.
-   `WorkflowRepository.java`: For interacting with the `workflow` table.
-   ...and so on for each entity.

### `service/`

This is the **Business Logic Layer**. This is the most important layer, containing the core logic and intelligence of the application. It coordinates the repositories to perform complex operations.

-   `WorkflowService.java`: Contains the logic for creating new workflows and starting workflow instances.
-   `ApprovalService.java`: Contains the critical logic for processing an approval or rejection. It checks user roles, evaluates rules, and updates the workflow instance's status.
-   `RuleEngineService.java`: A simple but powerful service that evaluates the JSON-based rules. It takes a rule and a `context` (a map of data) and determines if the rule's condition is met.
-   `AuditLogService.java`: A simple service that provides a centralized way to create new audit log entries.

---

## 4. The `src/main/resources` Directory

This directory contains non-Java files that are bundled with the application.

-   `application.properties`: This is the main configuration file for the Spring Boot application. Here, you define properties like the server port, database connection URL, username, password, and Hibernate settings (like `ddl-auto`, which automatically creates/updates database tables based on your entities).

---

## 5. The `target/` Directory

This directory is created by Maven during the build process. It is not part of the source code you write. It contains all the compiled Java classes (`.class` files), processed resources, and the final executable `.jar` file for the project. You can safely delete this folder; Maven will recreate it the next time you build the project.