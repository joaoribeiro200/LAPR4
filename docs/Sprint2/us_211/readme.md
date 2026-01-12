# US 211 - Register Users

## 1. Context

### 1.1 List of issues

**Analysis:**
- Enable administrators to register users through a console interface.
- Support initial user registration through a bootstrap process.
- Ensure that only authorized roles (Admin or Power User) can register users.

**Design:**
- User interface captures credentials and personal information.
- System provides feedback on validation (e.g., password strength, role selection).
- Integrates with role management and user service infrastructure.

**Implementation:**
- Implemented via `AddUserUI` and `AddUserController`.
- Utilizes `UserManagementService` for persistence and registration.
- Role selection performed via console menu with validation.

**Test:**
- Manual testing via CLI.
- Exception handling for duplicate or invalid users.

---

## 2. Requirements

**US211** – As Administrator, I want to be able to register users of the backoffice. This must also be achieved by a bootstrap process.

**Acceptance Criteria:**
- Administrator can input user information (username, password, email, name).
- Administrator can assign roles during registration.
- The system must enforce password complexity rules.
- The system should validate unique usernames and emails.
- The bootstrap process must support initial admin user creation.

---

## 3. Analysis

### 3.1 Domain Model (DM)

Includes entities:
- `SystemUser`: Domain object representing a registered user.
- `Role`: Represents user permissions and system access level.
- `ShodroneRoles`: Set of application-specific roles.

#### Domain Model Diagram

![US211 - Domain Model](png/domain-model/us211-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?            | Answer                      |
|----------------|-----------------------------------------------------|-----------------------------|
| Step 1         | ...capturing user input?                             | `AddUserUI`                 |
| Step 2         | ...validating password strength?                     | `AddUserUI.readValidPassword()` |
| Step 3         | ...checking for duplicate user or email?             | `UserManagementService`     |
| Step 4         | ...creating and persisting the user?                 | `AddUserController`         |
| Step 5         | ...retrieving assignable roles?                      | `AddUserController.getRoleTypes()` |

### 4.1 Realization

#### System Sequence Diagram (SSD)

![US211 - System Sequence Diagram](png/system-sequence-diagram/us211-ssd.png)

#### Class Diagram

![US211 - Class Diagram](png/class-diagram/us211-class-diagram.png)

---

## 5. Implementation

### 5.1 UI Layer
- **`AddUserUI`**: Collects user data, validates password, and manages role selection via a menu.

### 5.2 Application Layer
- **`AddUserController`**: Orchestrates user registration by interacting with authorization and user management services.

### 5.3 Domain/Infrastructure Layer
- **`SystemUser`**: Represents the user domain model.
- **`Role`** and **`ShodroneRoles`**: Defines and manages user permissions.
- **`UserManagementService`**: Handles business logic for user registration and integrity checks.
