# US 322 - List Maintenance Types

## 1. Context

This user story enables a Drone Tech to view all maintenance types in the system. The list should display each maintenance type's name, description, and whether it resets usage time.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can view all maintenance types.
- Ensure the system displays maintenance types in a clear, formatted way.
- Ensure proper authorization checks are in place.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports retrieving and displaying maintenance types.

**Implementation:**
- Implement the `ListMaintenanceTypeUI`, `ListMaintenanceTypeController`, and repository methods.
- Ensure the DTO and printer classes are properly used for displaying maintenance types.

**Test:**
- Unit tests for `ListMaintenanceTypeController`
- Unit tests for `ListMaintenanceTypeService`

---

## 2. Requirements

**US322** - As a Drone Tech, I want to list all maintenance types in the system.

**Acceptance Criteria:**
- The system must allow a Drone Tech to view all maintenance types.
- The list must display each maintenance type's name, description, and whether it resets usage time.
- The display should be properly formatted and easy to read.
- The user must be informed if there are no maintenance types in the system.

**Dependencies/References:**
- **US321 (Add Maintenance Type):** Maintenance types must exist in the system (e.g., created via "Register Maintenance Type" - US321, `RegisterMaintenanceTypeAction`).

**Client clarifications:**

No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`MaintenanceType`**: Represents a type of maintenance, with a name, optional description, and a flag for resetting usage time.

![Domain model](png\domain-model\us322-domain-model.png)
---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech?                                           | `ListMaintenanceTypeUI`                           |
|                | ...activating the UI from the menu?                                           | `ListMaintenanceTypeAction`                       |
| Step 2         | ...coordinating the overall use case?                                         | `ListMaintenanceTypeController`                   |
|                | ...retrieving all maintenance types?                                          | `ListMaintenanceTypeService`                      |
| Step 3         | ...persisting the maintenance types?                                          | `MaintenanceTypeRepository` (via Service)         |
| Step 4         | ...representing the maintenance types for display?                            | `MaintenanceTypeDTO`, `MaintenanceTypePrinter`    |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US322 - System Sequence Diagram](png/system-sequence-diagram/us322-ssd.png)

#### Class Diagram

![US322 - Class Diagram](png/class-diagram/us322-class-diagram.png)

### 4.2. Acceptance Tests

No tests due to non existent of specific domain layer.
---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.drones` package):**
   - `ListMaintenanceTypeUI`: Handles user interaction for:
     - Displaying a formatted list of maintenance types
     - Showing appropriate headers and column alignment
     - Handling empty state with "No data" message
   - `ListMaintenanceTypeAction`: Integrates the UI into the main menu (`MainMenu.java` under "Drone Management")

2. **Application Layer (`com.shodrone.dronemanagement.application` package):**
   - `ListMaintenanceTypeController`:
     - `listMaintenanceTypes()`: Delegates to service layer to fetch all maintenance types
   - `ListMaintenanceTypeService`:
     - `allMaintenanceTypes()`: 
       - Validates user authorization
       - Retrieves all maintenance types from repository
       - Converts domain objects to DTOs

3. **Domain Layer:**
   - `com.shodrone.dronemanagement.domain.MaintenanceType`: Entity representing a maintenance type
   - `com.shodrone.dronemanagement.dto.MaintenanceTypeDTO`: Data transfer object for displaying maintenance types
   - `com.shodrone.presentation.drones.MaintenanceTypePrinter`: Formats maintenance type information for display

4. **Persistence Layer:**
   - `MaintenanceTypeRepository`: Used by `ListMaintenanceTypeService` to:
     - Find all maintenance types (`findAll()`)

---

## 6. Integration/Demonstration

1. Ensure the `ListMaintenanceTypeAction` is correctly registered in `MainMenu.java` within the `buildDroneModelMenu()` method:
   ```java
   // In MainMenu.java
   private Menu buildDroneModelMenu() {
       final Menu menu = new Menu("🚁 Drone Management");
       // ... other items
       menu.addItem(LIST_MAINTENANCE_TYPE_OPTION, "📋 List maintenance types", new ListMaintenanceTypeAction());
       // ... other items
       return menu;
   }
   ```

2. To demonstrate, a Drone Tech or Power User would:
   a. Log in with appropriate permissions (`DRONE_TECH` or `POWER_USER`).
   b. Navigate to "🚁 Drone Management" -> "📋 List maintenance types".
   c. The UI (`ListMaintenanceTypeUI`) will:
      - Display a formatted table with headers
      - Show all maintenance types with their details
      - Display "No data" if no maintenance types exist

3. The result can be verified by:
   a. Checking that the displayed list matches the maintenance types in the database
   b. Verifying that the formatting is correct (column alignment, headers)
   c. Testing with an empty database to ensure proper "No data" message

---

## 7. Observations

- The `ListMaintenanceTypeController` and `ListMaintenanceTypeService` work together to handle the use case, with clear separation of concerns.
- The `ListMaintenanceTypeUI` extends `AbstractListUI` to leverage common listing functionality while customizing the display format.
- The `MaintenanceTypePrinter` handles the formatting of each maintenance type row, ensuring consistent display.
- Authorization checks are implemented at the service layer, ensuring only authorized users can access the list.
- The implementation follows the SOLID principles:
  - Single Responsibility: Each class has a clear, focused purpose
  - Open/Closed: The system is open for extension (new display formats) but closed for modification
  - Interface Segregation: Clean interfaces between layers
  - Dependency Inversion: High-level modules depend on abstractions
- Error handling is implemented at multiple levels:
  - Service layer validates user authorization
  - UI layer handles empty states gracefully
  - Repository layer manages data access errors

---