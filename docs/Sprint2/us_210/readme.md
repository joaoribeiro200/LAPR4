# US 210 - Authentication and Authorization

## 1. Context

### 1.1 List of issues

**Analysis:**
- Determine the authentication and authorization flow for the system.
- Ensure that users are authenticated before accessing any functionality.
- Implement role-based access control (RBAC) to manage permissions.

**Design:**
- Define the interaction between the user interface, controller, service layer, and authentication provider.
- Ensure that roles and permissions are enforced for various functionalities (e.g., only admins can access admin functions).

**Implementation:**
- Implement the `AuthenticationService`, `AuthorizationService`, and role-based access controllers.
- Ensure the `User` domain class supports user roles and permissions.

**Test:**
- Not yet implemented.

---

## 2. Requirements

**US210** - As a Project Manager, I want the system to support and apply authentication and authorization for all its users and functionalities.

**Acceptance Criteria:**
- Users must authenticate with a valid username and password before accessing the system.
- Only authorized users with the correct roles can access specific functionalities.
- Roles should be configurable (e.g., Admin, User, etc.).
- The system must securely store user credentials (using encryption, hashing, etc.).

**Dependencies/References:**
- US211 - User Registration
- US212 - User Roles Management
- US213 - Password Recovery

---

## 3. Analysis

### 3.1 Domain Model (DM)

The domain model includes the `SystemUser` entity and related value objects:

- `username`: The login identifier.
- `password`: A value object storing the hashed password.
- `email`: The user’s contact email.
- `name`: The user's full name.
- `roles`: A set of assigned roles with optional active flags.
- `active`: Boolean flag for account status.
- `resetToken`: Token used for password recovery/reset.

These elements form the basis for authentication and authorization in the system.

#### Domain Model Diagram

![US210 - Domain Model](png/class-diagram/us210-class-diagram.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?             | Answer                        |
|----------------|------------------------------------------------------|-------------------------------|
| Step 1         | ...authenticating the user?                          | `AuthenticationService`       |
|                | ...validating user permissions?                      | `AuthorizationService`        |
| Step 2         | ...creating the authentication tokens?               | `AuthenticationTokenService`  |
| Step 3         | ...storing user data securely?                       | `UserRepository`              |

### 4.1 Realization

#### System Sequence Diagram (SSD)

![US210 - System Sequence Diagram](png/system-sequence-diagram/us210-ssd.png)

#### Class Diagram

![US210 - Class Diagram](png/class-diagram/us210-class-diagram.png)

---

## 5. Implementation

The implementation includes the following key components:

### 5.1 UI Layer
- **`LoginUI`**: Prompts the user for username and password; sends them to the controller.

### 5.2 Application Layer
- **`AuthenticationController`**: Manages the login flow.
- **`AuthenticationService`**: Verifies the username and password using the repository and encoder.
- **`AuthorizationService`**: Checks if a user has the right role.

### 5.3 Domain Layer
- **`SystemUser`**: Represents the user entity.
- **`RoleSet`**, **`RoleAssignment`**, **`Role`**: Used to define and manage permissions.

### 5.4 Infrastructure Layer
- **`UserRepository`**: Responsible for querying and persisting user data.
- **`PasswordEncoder`**: Used to hash and verify passwords securely.
