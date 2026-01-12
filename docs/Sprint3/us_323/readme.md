# US 323 - Edit Maintenance Type

## 1. Context

This user story enables a Drone Tech to edit existing maintenance types in the system. The system allows editing of maintenance type properties (name, description, and whether it resets usage time) but only for maintenance types that don't have associated maintenance records.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can edit maintenance types
- Ensure only maintenance types without associated records can be edited
- Validate user permissions and input data
- Handle cases where maintenance type cannot be edited

**Design:**
- Define the interaction between UI, controller, and service layers
- Design validation logic for checking if a maintenance type can be edited
- Plan the edit workflow and user feedback

**Implementation:**
- Implement the `EditMaintenanceTypeUI`, `EditMaintenanceTypeController`, and service methods
- Add validation logic to check for associated maintenance records
- Implement proper error handling and user feedback

**Test:**
- Unit tests for `EditMaintenanceTypeController`
- Unit tests for `EditMaintenanceTypeService`

---

## 2. Requirements

**US323** - As a Drone Tech, I want to edit an existing maintenance type.

**Acceptance Criteria:**
- The system must allow a Drone Tech to edit maintenance types
- Only maintenance types without stored maintenance records can be edited
- The system must validate user permissions (DRONE_TECH or POWER_USER)
- The system must provide clear feedback when a maintenance type cannot be edited
- The system must allow editing of:
  - Maintenance type name
  - Maintenance type description
  - Whether the maintenance type resets usage time

**Dependencies/References:**
- **US321 (Add Maintenance Type):** Maintenance types must exist in the system
- **US322 (List Maintenance Types):** Users need to be able to view maintenance types before editing

**Client clarifications:**

No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`MaintenanceType`**: Represents a type of maintenance, with a name, optional description, and a flag for resetting usage time
- **`RecordMaintenance`**: Used to check if a maintenance type has associated records

![Domain model](png/domain-model/us323-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech?                                           | `EditMaintenanceTypeUI`                           |
|                | ...activating the UI from the menu?                                           | `EditMaintenanceTypeAction`                       |
| Step 2         | ...coordinating the overall use case?                                         | `EditMaintenanceTypeController`                   |
|                | ...validating and performing the edit?                                        | `EditMaintenanceTypeService`                      |
| Step 3         | ...checking if maintenance type can be edited?                                | `EditMaintenanceTypeService`                      |
| Step 4         | ...persisting the maintenance type changes?                                   | `MaintenanceTypeRepository` (via Service)         |
| Step 5         | ...representing the maintenance type for display?                             | `MaintenanceTypeDTO`                              |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US323 - System Sequence Diagram](png/system-sequence-diagram/us323-ssd.png)

#### Class Diagram

![US323 - Class Diagram](png/class-diagram/us323-class-diagram.png)

### 4.2. Acceptance Tests

No tests due to non existent of specific domain layer.

---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.drones` package):**
   - `EditMaintenanceTypeUI`: Handles user interaction for:
     - Displaying existing maintenance types
     - Selecting a maintenance type to edit
     - Inputting new values
     - Showing appropriate feedback messages
   - `EditMaintenanceTypeAction`: Integrates the UI into the main menu

2. **Application Layer (`com.shodrone.dronemanagement.application` package):**
   - `EditMaintenanceTypeController`:
     - `canEditMaintenanceType()`: Checks if a maintenance type can be edited
     - `editMaintenanceType()`: Handles the edit operation
     - `deleteMaintenanceType()`: Handles deletion of maintenance types
   - `EditMaintenanceTypeService`:
     - Validates user authorization
     - Checks for associated maintenance records
     - Performs the edit operation
     - Handles deletion of maintenance types

3. **Domain Layer:**
   - `MaintenanceType`: Entity with methods for changing properties
   - `RecordMaintenance`: Used to check for associated records
   - `MaintenanceTypeDTO`: Data transfer object for maintenance type data

4. **Persistence Layer:**
   - `MaintenanceTypeRepository`: Used to:
     - Find maintenance types by ID
     - Save changes to maintenance types
     - Delete maintenance types

---

## 6. Integration/Demonstration

1. Ensure the `EditMaintenanceTypeAction` is correctly registered in the menu system.

2. To demonstrate, a Drone Tech or Power User would:
   a. Log in with appropriate permissions (`DRONE_TECH` or `POWER_USER`)
   b. Navigate to the edit maintenance type option
   c. Select a maintenance type to edit
   d. Enter new values for the selected properties
   e. Confirm the changes

3. The result can be verified by:
   a. Checking that the changes are persisted in the database
   b. Verifying that maintenance types with records cannot be edited
   c. Testing with invalid inputs to ensure proper validation
   d. Checking that unauthorized users cannot access the functionality

---

## 7. Observations

- The implementation follows a clear separation of concerns between UI, application, and domain layers
- Proper validation is implemented at multiple levels:
  - User authorization checks
  - Maintenance type editability validation
  - Input data validation
- The system provides clear feedback to users about:
  - Available maintenance types
  - Whether a maintenance type can be edited
  - Success or failure of edit operations
- Error handling is implemented throughout the system:
  - Service layer handles authorization and validation
  - UI layer provides user-friendly error messages
  - Repository layer manages data access errors
- The implementation follows SOLID principles:
  - Single Responsibility: Each class has a focused purpose
  - Open/Closed: The system is extensible for new features
  - Interface Segregation: Clean interfaces between layers
  - Dependency Inversion: High-level modules depend on abstractions