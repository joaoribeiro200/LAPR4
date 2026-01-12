# US212 - Disable/Enable Users

## 1. Context

### 1.1 List of Issues

**Analysis:**
- Administrators must be able to deactivate and reactivate system users.
- Only users with appropriate roles (Admin or Power User) can perform this action.

**Design:**
- UI lists all users with current status and allows selection.
- Controller validates authorization and toggles user status.
- Uses service layer (`UserManagementService`) to perform changes.

**Implementation:**
- UI: `ToggleUserStatusUI`
- Application Logic: `ToggleUserStatusController`
- Domain Model: `SystemUser`, `UserStatus` (implied)
- Authorization: `AuthorizationService` with role checks

---

## 2. Requirements

**US212** – As Administrator, I want to be able to disable/enable users of the backoffice.

**Acceptance Criteria:**
- System shows a list of registered users with their current status.
- Admin can select a user and toggle between active/inactive.
- Only users with `ADMIN` or `POWER_USER` roles can perform this.
- The system shows success or error messages accordingly.

---

## 3. Analysis

### 3.1 Domain Model

Involves:
- `SystemUser`: Has an active/inactive status.
- `UserManagementService`: Changes user status.
- `ShodroneRoles`: Restricts operation to certain roles.

#### Domain Model Diagram

![US212 - Domain Model](png/domain-model/us212-domain-model.png)

---

## 4. Design

| Interaction ID | Question                                          | Answer                                 |
|----------------|--------------------------------------------------|----------------------------------------|
| Step 1         | Who retrieves all users?                         | `ToggleUserStatusController.allUsers()` |
| Step 2         | Who validates permissions?                       | `AuthorizationService`                 |
| Step 3         | Who activates/deactivates the user?              | `UserManagementService`                |
| Step 4         | Where is the status displayed and user selected? | `ToggleUserStatusUI`                   |

### 4.1 Realization

#### System Sequence Diagram (SSD)

![US212 - System Sequence Diagram](png/system-sequence-diagram/us212-ssd.png)

#### Class Diagram

![US212 - Class Diagram](png/class-diagram/us212-class-diagram.png)

---

## 5. Implementation

### 5.1 UI Layer
- `ToggleUserStatusUI`: Displays users, reads selection, and calls toggle logic.

### 5.2 Application Layer
- `ToggleUserStatusController`: Retrieves users, validates authorization, and toggles status.

### 5.3 Service Layer
- `UserManagementService`: Activates or deactivates a `SystemUser`.
