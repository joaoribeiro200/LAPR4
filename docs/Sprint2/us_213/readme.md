# US213 - List Users

## 1. Context

### 1.1 Overview

Administrators need the ability to view all system users within the backoffice application, including their current status (active/inactive). This functionality supports system audits, access control reviews, and overall user management.

---

## 2. Requirements

**US213** – As Administrator, I want to be able to list the users of the backoffice, including their status.

### Acceptance Criteria
- The list should display: username, first name, last name, and status (active/inactive).
- Only users with roles `ADMIN` or `POWER_USER` may access this functionality.
- A proper message must be shown if no users exist.

---

## 3. Analysis

### 3.1 Involved Entities

- `SystemUser`: represents a user in the system.
- `ListUsersController`: application-level controller providing access to user data.
- `AuthorizationService`: ensures only authorized users (ADMIN or POWER_USER) may view the list.
- `UserManagementService`: service that retrieves user data from the persistence layer.

### 3.2 Domain Model

![US213 - Domain Model](png/domain-model/us213-domain-model.png)

---

## 4. Design

### 4.1 Key Questions & Answers

| Step | Question                             | Answer                                     |
|------|--------------------------------------|--------------------------------------------|
| Q1   | Who triggers the action?             | Administrator via the `ListUsersUI`        |
| Q2   | Who retrieves the user data?         | `ListUsersController`                      |
| Q3   | How is access authorization handled? | Through `AuthorizationService`             |
| Q4   | Who handles the data display?        | `SystemUserPrinter` via the UI layer       |

### 4.2 System Sequence Diagram (SSD)

![US213 - System Sequence Diagram](png/system-sequence-diagram/us213-ssd.png)

### 4.3 Class Diagram

![US213 - Class Diagram](png/class-diagram/us213-class-diagram.png)

---

## 5. Implementation

### 5.1 User Interface
- Implemented using `ListUsersUI`, which extends `AbstractListUI<SystemUser>`.
- Users are listed using a table layout.
- The class `SystemUserPrinter` is used to render each user.

### 5.2 Application Logic
- `ListUsersController` is responsible for retrieving all users after verifying permissions.

### 5.3 Services
- `UserManagementService` provides
