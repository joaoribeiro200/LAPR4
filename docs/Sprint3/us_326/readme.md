# US 326 - Add Maintenance Record to Drone

## 1. Context

This user story enables a Drone Tech to add a maintenance record to a specific drone in the system. The system allows recording maintenance activities performed on drones, including the maintenance type, description, and automatically tracks the drone's current usage time at the time of maintenance. If the maintenance type resets usage time, the drone's usage counter is reset and its status may be updated.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can add a maintenance record to a drone
- Ensure the system validates that both the drone and maintenance type exist
- Implement proper handling of maintenance types that reset usage time
- Design the workflow for selecting drone and maintenance type
- Handle cases where no drones or maintenance types are available

**Design:**
- Define the interaction between UI, controller, and domain layers
- Design the maintenance record creation process
- Define the validation rules for maintenance record creation

**Implementation:**
- Implement the `AddMaintenanceRecordToDroneUI`, `AddMaintenanceRecordController`, and domain methods
- Add proper handling of maintenance types that reset usage time
- Implement comprehensive error handling and user feedback

**Test:**
- Unit tests for `RecordMaintenance` domain entity

---

## 2. Requirements

**US326** - As a Drone Tech, I want to add a maintenance record to a drone.

**Acceptance Criteria:**
- The system must allow a Drone Tech to select a drone from the available drones in the system
- The system must allow selecting a maintenance type from the available maintenance types
- The system must require a description for the maintenance record
- The system must record the current usage time of the drone at the time of maintenance
- The system must automatically record the date and time of the maintenance
- The system must record the user who performed the maintenance
- If the maintenance type resets usage time, the system must:
  - Reset the drone's current usage time to 0
  - Change the drone's status from NEEDS_MAINTENANCE to ACTIVE if applicable
- The system must validate user permissions (DRONE_TECH or POWER_USER)
- The system must provide clear feedback when the maintenance record is successfully added
- The system must handle errors gracefully (non-existent drone, non-existent maintenance type)
- The system must display the created maintenance record details to the user

**Dependencies/References:**
- **US321 (Add Maintenance Type):** Maintenance types must exist before they can be used in maintenance records
- **US322 (List Maintenance Types):** The system needs to list available maintenance types for selection
- **Drone Management:** Drones must exist in the system before maintenance can be recorded

**Client Clarifications:**
- What happens if a maintenance type resets usage time? R: The drone's usage time is reset to 0 and if the drone was in NEEDS_MAINTENANCE status, it should be activated again.
- Should the system track who performed the maintenance? R: Yes, the system should record the authenticated user who added the maintenance record.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`Drone`**: Represents a drone in the system with usage tracking and maintenance history
- **`RecordMaintenance`**: Represents a maintenance record with:
  - Maintenance type ID reference
  - Description of the maintenance performed
  - Recorded date and time
  - Current usage time at the time of maintenance
  - User who performed the maintenance
  - Associated drone
- **`MaintenanceType`**: Represents a type of maintenance with a flag indicating if it resets usage time
- **`DroneStatus`**: Enum representing drone status (ACTIVE, NEEDS_MAINTENANCE, MAINTENANCE, DEACTIVATED)

![Domain model](png\domain-model\us326_domain_model.png)

---

## 4. Design

### 4.1. Design Decisions

1. **Maintenance Record Creation:**
   - Decision: Create maintenance records through the Drone aggregate
   - Alternative Considered: Direct repository save of RecordMaintenance
   - Justification: Maintains domain integrity and allows the Drone to manage its own maintenance history

2**Error Handling:**
   - Decision: Validate drone and maintenance type existence before processing
   - Alternative Considered: Let domain layer handle validation
   - Justification: Early validation provides better user feedback

3**Usage Time Reset and Status Update:**
- Decision: The Drone aggregate is responsible for resetting its usage time and updating its status if a maintenance type indicates so.
- Alternative Considered: Controller or Service handling this logic.
- Justification: This logic is intrinsic to the Drone's state and behavior, aligning with DDD principles of keeping business logic within the aggregate.

### 4.2. Realization

#### System Sequence Diagram (SSD)

![US325 - System Sequence Diagram](png\system-sequence-diagram\us326_sequence_diagram.png)

#### Class Diagram

![US325 - Class Diagram](png\class-diagram\us326_class_diagram.png)

## 5. Test Planning and Results

### 5.1. Unit Tests

The following unit tests were implemented in `RecordMaintenanceTest.java`:

1. **Record Creation Tests:**
   ```java
   @Test
   void ensureRecordMaintenanceCanBeCreatedWithValidData();
   ```
    - Verifies that a RecordMaintenance object can be successfully instantiated with all required valid parameters.
    - Result: ✅ PASSED

2. **Null Parameter Validation Tests:**
   ```java
   @Test
   void ensureRecordMaintenanceThrowsExceptionWhenDroneIsNull();
   @Test
   void ensureRecordMaintenanceThrowsExceptionWhenUserIsNull();
   @Test
   void ensureRecordMaintenanceThrowsExceptionWhenMaintenanceTypeIdIsNull();
   ```
    - Verifies that IllegalArgumentException is thrown if essential constructor parameters (drone, user, maintenanceTypeId) are null.
    - Results: ✅ PASSED

3. **Identity and Equality Tests:**
   ```java
   @Test
   void ensureSameAsReturnsTrueForSameId();
   @Test
   void ensureSameAsReturnsFalseForDifferentObjects();
   ```
    - Verifies the sameAs method correctly identifies entities with the same ID and distinguishes different objects.
    - Results: ✅ PASSED

4. **Complete Listing Tests:**
   ```java
   @Test
   void ensureToDTOReturnsCorrectValues();
   ```
    - Verifies that the toDTO method correctly converts a RecordMaintenance entity to its corresponding DTO, mapping all relevant fields.
    - Result: ✅ PASSED

---

### 5.2. Manual Tests

1. **User Interface and Workflow:**
   - Verify that the UI displays lists of available drones and maintenance types for selection.
   - Verify successful selection of a drone and a maintenance type.
   - Verify that the description input is mandatory.
   - Verify correct display of the created maintenance record details upon success.
    - Results: ✅ PASSED

2. **Business Logic Validation:**
   - Test adding a record with a maintenance type that does not reset usage time: Drone's usage time should remain unchanged, status should not change from ACTIVE.
   - Test adding a record with a maintenance type that does reset usage time: Drone's usage time should reset to 0. If drone was NEEDS_MAINTENANCE, status should change to ACTIVE.
   - Verify that the recorded date/time and user are correctly captured.
    - Results: ✅ PASSED

## 6. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.drones` package):**
   - `AddMaintenanceRecordToDroneUI`: Handles user interaction for:
     - Displaying available drones with their details
     - Displaying available maintenance types with their details
     - Prompting for drone serial number selection
     - Prompting for maintenance type ID selection
     - Prompting for maintenance description
     - Displaying success message with record details
     - Handling error cases and user cancellation
   - `AddMaintenanceRecordToDroneAction`: Integrates the UI into the main menu (`MainMenu.java` under "Drone Management")

2. **Application Layer (`com.shodrone.dronemanagement.application` package):**
   - `AddMaintenanceRecordController`:
     - `addRecordToDrone(String serialNumber, String maintenanceTypeId, String description)`:
       - Validates user authorization (must be `POWER_USER` or `DRONE_TECH`)
       - Validates drone existence using `DroneRepository.findBySerialNumber()`
       - Validates maintenance type existence using `MaintenanceTypeRepository.findById()`
       - Creates maintenance record through `Drone.recordMaintenance()`
       - Handles usage time reset logic for maintenance types that reset usage time
       - Updates drone status from NEEDS_MAINTENANCE to ACTIVE when applicable
       - Saves the updated drone to repository
       - Returns `RecordMaintenanceDTO` with the created record details
     - `listAllDrones()`: Returns all available drones for selection
     - `listAllMaintenanceTypes()`: Returns all available maintenance types for selection

3. **Domain Layer:**
   - `com.shodrone.dronemanagement.domain.Drone`: Enhanced with maintenance recording capabilities:
     - `recordMaintenance(Long maintenanceTypeId, String description, SystemUser user)`: Creates a new maintenance record
     - `recordMaintenance(Long maintenanceTypeId, String description, SystemUser user, LocalDateTime recordedAt)`: Overloaded version with custom timestamp
     - `resetCurrentUsageTime()`: Resets the drone's current usage time to 0
     - `activate()`: Changes drone status to ACTIVE
     - `getRecordHistory()`: Returns the list of maintenance records for this drone
   - `com.shodrone.dronemanagement.domain.RecordMaintenance`: Entity representing a maintenance record with:
     - `id`: Unique identifier (auto-generated)
     - `maintenanceTypeId`: Reference to the maintenance type
     - `actualSessionTimeMinutes`: Drone's usage time at the time of maintenance
     - `recordedAt`: Timestamp when the maintenance was recorded
     - `description`: Description of the maintenance performed
     - `drone`: Reference to the drone that received maintenance
     - `user`: Reference to the user who recorded the maintenance
     - `toDTO()`: Converts to DTO for presentation layer
   - `com.shodrone.dronemanagement.domain.MaintenanceType`: Used to check if maintenance type resets usage time
   - `com.shodrone.dronemanagement.dto.RecordMaintenanceDTO`: Data transfer object for displaying maintenance record information

4. **Persistence Layer:**
   - `DroneRepository`: Used by `AddMaintenanceRecordController` to:
     - Find drones by serial number
     - Find all drones for listing
     - Save updated drone with new maintenance record
   - `MaintenanceTypeRepository`: Used by `AddMaintenanceRecordController` to:
     - Find maintenance types by ID
     - Find all maintenance types for listing

---

## 7. Demonstration

1. Prerequisites:
    - Ensure at least one drone exists in the system.
    - Ensure at least one maintenance type exists (ideally, one that resets usage time and one that doesn't).
    - Log in as a user with DRONE_TECH or POWER_USER role.
2. Steps:
    - a. Navigate to the drone management menu and select "Add maintenance record to drone".
    - b. The UI (AddMaintenanceRecordToDroneUI) will display a list of available drones (e.g., serial number, model, status, current usage time).
    - c. Select a drone by entering its serial number.
    - d. The UI will display a list of available maintenance types (e.g., ID, name, resets usage time flag).
    - e. Select a maintenance type by entering its ID.
    - f. Enter a description for the maintenance (e.g., "Routine check-up and oil change").
    - g. The system processes the request:
    - i. The AddMaintenanceRecordController validates the drone and maintenance type.
    - ii. The Drone aggregate creates a RecordMaintenance object.
    - iii. If the selected maintenance type resets usage time, the drone's currentUsageTime is reset to 0, and if its status was NEEDS_MAINTENANCE, it's changed to ACTIVE.
    - iv. The drone (with the new record and potentially updated status/usage time) is saved.
    - h. A success message is displayed, showing details of the created maintenance record (ID, type, description, date, user, etc.).
3. Verification:
    - a. Use US325 ("List Maintenance History of a Drone") for the selected drone and verify the new record appears with correct details.
    - b. Check the drone's details (e.g., through a "List Drones" feature):
    - i. Verify its currentUsageTime (should be 0 if a resetting maintenance type was used).
    - ii. Verify its status (should be ACTIVE if it was NEEDS_MAINTENANCE and a resetting maintenance type was used).
    - c. (Optional) Inspect the database record_maintenance table and the drone's table to confirm data persistence.
---

## 8. Observations

### 8.1. Technical Observations

1. **Domain Model:**
   - The maintenance records are properly encapsulated within the Drone aggregate
   - Usage time reset logic is handled consistently across the system
   - Proper validation ensures data integrity

2. **Error Handling:**
   - Comprehensive validation at multiple layers
   - Clear error messages for different failure scenarios
   - Graceful handling of edge cases (empty lists, invalid inputs)

3. **User Experience:**
   - Clear display of available options reduces input errors
   - Detailed success messages provide confirmation of action

### 8.2. Business Logic Considerations

1. **Maintenance Type Integration:**
   - The system properly integrates with existing maintenance types
   - Usage time reset functionality is correctly implemented
   - Status transitions follow business rules

2. **Audit Trail:**
   - All maintenance records include timestamp and user information
   - Complete traceability of maintenance activities
   - Integration with drone usage tracking

### 8.3. Possible Improvements

1. **Potential Enhancements:**
   - Add validation for maintenance description length
   - Implement maintenance scheduling capabilities
   - Add support for maintenance costs tracking

---
