# US 327 - Record and List Drone Usage

## 1. Context

This user story enables a Drone Tech to record drone usage sessions and list usage logs for a specific drone. The system provides functionality to register usage time for operational drones and view the historical usage records, helping track drone utilization and maintenance schedules. The functionality supports both recording new usage sessions and listing all existing usage logs for a selected drone.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can record drone usage time with a description.
- Implement validation to ensure only operational drones (status ACTIVE) can have usage recorded.
- Design the interface for listing usage logs for a specific drone.
- Define how drone status automatically transitions to NEEDS_MAINTENANCE when usage thresholds are met.
- Ensure proper permission checks for Drone Tech or Power User roles.

**Design:**
- Define the interaction between UI, controller, and domain layers for both recording and listing usage.
- Design the usage recording logic within the `Drone` aggregate, including business rule validation and status updates.
- Plan the display format for usage logs, ensuring all required information is presented.
- Detail the mechanism for automatic status changes based on maintenance thresholds defined in the drone's model.

**Implementation:**
- Implement the `RecordDroneUsageUI` (handling both record and list actions), `RecordDroneUsageController`, and relevant domain methods (`Drone.recordUsage()`, `Drone.getUsageLogs()`).
- Add usage recording functionality to the `Drone` domain class, including accumulation of `currentUsageTime` and managing a collection of `UsageLog` entities.
- Implement robust error handling for invalid inputs, incorrect drone states, and permission issues.
- Ensure proper persistence of `UsageLog` entities and updates to the `Drone`'s state (usage time, status).

**Test:**
- Unit tests for the `Drone.recordUsage()` method (covering valid usage recording, status validation, usage time accumulation, and automatic transition to `NEEDS_MAINTENANCE`).
- Unit tests for the `UsageLog` domain class (covering instantiation, data integrity, and DTO conversion).

---

## 2. Requirements

**US327** - As a Drone Tech, I want to record and list drone usage.

**Acceptance Criteria:**
- The system must allow a Drone Tech to record usage time for any operational drone.
- The system must validate that only drones with status `ACTIVE` can have usage recorded.
- The system must prevent recording usage for drones in `MAINTENANCE`, `NEEDS_MAINTENANCE`, or `DEACTIVATED` status.
- The system must require a positive number of minutes for usage time (greater than 0).
- The system must require a description for each usage log entry.
- The system must automatically update the drone's `currentUsageTime` by adding the newly recorded session usage time.
- The system must automatically change the drone's status to `NEEDS_MAINTENANCE` when its `currentUsageTime` reaches or exceeds the `maintenanceThreshold` defined in its `DroneModel`.
- The system must allow listing all usage logs for a specific drone.
- The system must display detailed information for each usage log:
    - Record ID (of the UsageLog)
    - Recorded date and time
    - Session usage time in minutes
    - Description
- The system must validate user permissions (DRONE_TECH or POWER_USER).
- The system must provide clear feedback when operations succeed (e.g., "Usage recorded successfully") or fail (e.g., "Drone is not active", "Usage time must be positive").
- The system must handle cases where no usage logs exist for a drone when listing (e.g., "No usage logs found for this drone").
- The system must persist all usage logs and maintain drone state consistency (usage time, status) in the database.

**Dependencies/References:**
- **Drone Management (US for Add Drone, Add Drone Model):** Requires active drones in the system with an associated `DroneModel` that defines a `maintenanceThreshold`.
- **User Management:** Requires proper authentication and authorization for DRONE_TECH or POWER_USER roles.
- **Maintenance System:** Integration with maintenance threshold monitoring for automatic status transitions.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities and value objects involved are:
- **`Drone`**: The aggregate root. It manages its own usage logs, current total usage time, and status. It knows its `DroneModel` to check the `maintenanceThreshold`.
- **`UsageLog`**: An entity representing a single drone usage session. It contains:
    - Session usage time (minutes)
    - Description of the usage
    - Recorded date and time
    - A reference to the `Drone` it belongs to.
- **`DroneStatus`**: Enum representing drone operational states (ACTIVE, NEEDS_MAINTENANCE, MAINTENANCE, DEACTIVATED).
- **`DroneModel`**: Contains the `maintenanceThreshold` for a type of drone.

![Domain model](png\domain-model\us327_domain_model.png)

### 3.2 System Sequence Diagram (SSD)

**Record Usage Flow:**
1.  DroneTech requests to record drone usage.
2.  System presents a list of available (preferably active) drones.
3.  DroneTech selects a drone (e.g., by serial number).
4.  DroneTech inputs usage time (minutes) and a description.
5.  System validates drone status, input data.
6.  System:
    a. Creates a new `UsageLog`.
    b. Adds the log to the Drone.
    c. Updates the Drone's `currentUsageTime`.
    d. Checks if `currentUsageTime` >= `maintenanceThreshold`.
    e. If so, updates Drone's status to `NEEDS_MAINTENANCE`.
    f. Persists changes.
7.  System confirms successful recording and displays updated drone info.

**List Usage Logs Flow:**
1.  DroneTech requests to list usage logs for a drone.
2.  System presents a list of available drones.
3.  DroneTech selects a drone (e.g., by serial number).
4.  System retrieves all `UsageLog` entities associated with the selected Drone.
5.  System displays the list of usage logs or a message if none are found.

---

## 4. Design

### 4.1. Design Decisions

1.  **Usage Log Management:**
    *   **Decision:** `UsageLog` instances are entities managed as part of the `Drone` aggregate. The `Drone` class will have a method like `recordUsage()` that creates and adds a `UsageLog` to its internal collection.
    *   **Alternative Considered:** `UsageLog` as a separate aggregate with its own repository.
    *   **Justification:** `UsageLog` inherently belongs to a `Drone` and its lifecycle is tied to the drone. Managing it within the `Drone` aggregate ensures consistency and encapsulates related logic (like updating `currentUsageTime` and checking thresholds).

2.  **Status Transition Logic:**
    *   **Decision:** The logic for checking the maintenance threshold and updating the drone's status to `NEEDS_MAINTENANCE` will reside within the `Drone.recordUsage()` method.
    *   **Alternative Considered:** Handling this logic in an Application Service or a Domain Service.
    *   **Justification:** This is a core business rule directly affecting the `Drone`'s state based on its own data (`currentUsageTime` and `model.maintenanceThreshold`). Keeping it within the aggregate aligns with DDD principles.

3.  **Data Validation:**
    *   **Decision:** Input validation (positive usage time, non-empty description) will occur in the Application Service (`RecordDroneUsageController`) before calling the domain. Drone status validation (`isActive`) will also be checked in the service or at the entry of the domain method. The domain method will re-assert its preconditions.
    *   **Alternative Considered:** All validation solely in the domain.
    *   **Justification:** Early validation in the service provides quicker feedback to the user and avoids unnecessary domain calls. The domain still protects its invariants.

### 4.2. Realization

#### System Sequence Diagram (SSD) for Record Usage

![US327 - Record Usage - System Sequence Diagram](png\system-sequence-diagram\us327_record_usage_sequence.png)

#### System Sequence Diagram (SSD) for List Usage

![US327 - List Usage - System Sequence Diagram](png\system-sequence-diagram\us327_list_usage_sequence.png)

#### Class Diagram

![US327 - Class Diagram](png\class-diagram\us327_class_diagram.png)

---

## 5. Test Planning and Results

### 5.1. Unit Tests

The following unit tests were implemented for the `UsageLog` entity in `UsageLogTest.java`:

1.  **UsageLog Creation and Validation:**
    ```java
    @Test
    void ensureUsageLogCanBeCreatedWithValidData();
    @Test
    void ensureUsageLogCanBeCreatedWithCustomRecordedAt();
    @Test
    void ensureUsageLogCannotBeCreatedWithNullDrone();
    @Test
    void ensureUsageLogCannotBeCreatedWithZeroSessionTime();
    @Test
    void ensureUsageLogCannotBeCreatedWithNegativeSessionTime();
    ```
    - Verifies correct instantiation with valid data and custom timestamps.
    - Verifies that `IllegalArgumentException` is thrown for invalid parameters (null drone, non-positive session time).
    - Result: ✅ PASSED

2.  **DTO Conversion:**
    ```java
    @Test
    void ensureToDTOMapsCorrectly();
    ```
    - Verifies that the `toDTO()` method accurately converts a `UsageLog` entity to its `UsageLogDTO` representation.
    - Result: ✅ PASSED

3.  **Equality and Hashing:**
    ```java
    @Test
    void ensureSameAsComparesCorrectly();
    @Test
    void ensureHashCodeIsConsistent();
    ```
    - Verifies the `sameAs` logic (though `UsageLog` is an entity and typically compared by ID, the provided test checks value-based equality before ID persistence).
    - Verifies `hashCode` consistency.
    - Result: ✅ PASSED

4.  **String Representation:**
    ```java
    @Test
    void ensureToStringContainsImportantInformation();
    ```
    - Verifies that the `toString()` method provides a meaningful representation of the `UsageLog`.
    - Result: ✅ PASSED

### 5.2. Manual Tests

1.  **Record Usage - UI and Workflow:**
    - Verify UI displays active drones for selection.
    - Successfully record usage for an active drone with valid time and description.
    - Verify feedback message on success.
    - Verify drone's `currentUsageTime` is updated.
    - Results: ✅ PASSED

2.  **Record Usage - Business Logic & Validation:**
    - Attempt to record usage for a drone in `MAINTENANCE`, `NEEDS_MAINTENANCE`, `DEACTIVATED` status; verify rejection with an appropriate message.
    - Attempt to record usage with zero or negative minutes; verify rejection.
    - Attempt to record usage with an empty description; verify rejection.
    - Record usage that brings `currentUsageTime` exactly to `maintenanceThreshold`; verify status changes to `NEEDS_MAINTENANCE`.
    - Record usage that brings `currentUsageTime` above `maintenanceThreshold`; verify status changes to `NEEDS_MAINTENANCE`.
    - Results: ✅ PASSED

3.  **List Usage Logs - UI and Workflow:**
    - Verify UI displays drones for selection.
    - Select a drone with existing usage logs; verify logs are displayed correctly with all required details (ID, date/time, session time, description).
    - Select a drone with no usage logs; verify an appropriate message is displayed (e.g., "No usage logs found").
    - Results: ✅ PASSED

---

## 6. Implementation

### 6.1 Key Implementation Classes

1.  **UI Layer (`com.shodrone.presentation.drones` package):**
    *   `RecordDroneUsageUI`: A console-based UI that offers options to either "Record Drone Usage" or "List Drone Usage Logs".
        *   For recording: Lists active drones, prompts for drone selection, usage minutes, and description. Displays success/failure messages.
        *   For listing: Lists all drones, prompts for drone selection. Displays usage logs in a formatted manner or a "no logs found" message.
    *   `RecordDroneUsageAction`: Integrates the `RecordDroneUsageUI` into the main menu.

2.  **Application Layer (`com.shodrone.dronemanagement.application` package):**
    *   `RecordDroneUsageController`:
        *   `listActiveDrones()`: Returns a list of `DroneDTO`s for drones that are currently `ACTIVE`.
        *   `listAllDrones()`: Returns a list of all `DroneDTO`s (for selecting drone to list logs).
        *   `recordDroneUsage(String droneSerialNumber, int minutesUsed, String description)`:
            *   Validates user authorization (DRONE_TECH or POWER_USER).
            *   Finds the `Drone` by `droneSerialNumber`.
            *   Validates drone existence.
            *   Validates `minutesUsed` > 0 and `description` is not empty.
            *   Calls `drone.recordUsage(minutesUsed, description, LocalDateTime.now())`.
            *   Saves the updated `Drone` aggregate using `DroneRepository`.
            *   Returns the created `UsageLogDTO`.
        *   `listUsageLogsForDrone(String droneSerialNumber)`:
            *   Validates user authorization.
            *   Finds the `Drone` by `droneSerialNumber`.
            *   Retrieves `UsageLog`s via `drone.getUsageLogs()` (or directly if fetched eagerly).
            *   Converts `UsageLog` entities to `UsageLogDTO`s.
            *   Returns a list of `UsageLogDTO`s.

3.  **Domain Layer (`com.shodrone.dronemanagement.domain` package):**
    *   `Drone`:
        *   `private List<UsageLog> usageLogs = new ArrayList<>();`
        *   `private int currentUsageTime;`
        *   `public UsageLog recordUsage(int minutesUsed, String logDescription, LocalDateTime recordedAt)`:
        *   `public List<UsageLog> getUsageLogs()`: Returns an unmodifiable view of `this.usageLogs`.
    *   `UsageLog`: Entity representing a usage session as described (with constructor validation from `UsageLogTest`). Includes `toDTO()` method.
    *   `DroneModel`: Contains `getMaintenanceThreshold()`.
    *   `UsageLogDTO`: Data Transfer Object for `UsageLog`.

4.  **Persistence Layer:**
    *   `DroneRepository`: Used by `RecordDroneUsageController` to find drones by serial number and save the updated `Drone` aggregate (which will cascade persistence to new `UsageLog` entities due to composition).

---

## 7. Demonstration

1.  **Prerequisites:**
    *   Log in as a user with `DRONE_TECH` or `POWER_USER` role.
    *   Ensure there's at least one `Drone` in `ACTIVE` status with an associated `DroneModel` that has a `maintenanceThreshold` (e.g., 100 minutes).

2.  **Record Usage:**
    a. Navigate to the menu option for "Record Drone Usage".
    b. The UI lists active drones (e.g., "SN001 - ModelX - ACTIVE - Usage: 50/100 min").
    c. Select drone "SN001".
    d. Enter usage time: `30` minutes.
    e. Enter description: "Routine surveillance flight".
    f. System confirms: "Usage recorded successfully for drone SN001. New total usage: 80/100 min. Status: ACTIVE."
    g. Record more usage: Select "SN001", time: `30` minutes, description: "Extended patrol".
    h. System confirms: "Usage recorded successfully for drone SN001. New total usage: 110/100 min. Status: NEEDS_MAINTENANCE."

3.  **List Usage Logs:**
    a. Navigate to the menu option for "List Drone Usage Logs".
    b. The UI lists all drones. Select drone "SN001".
    c. System displays:
    ```
    Usage Logs for Drone SN001:
    -----------------------------------------------------------------------
    | ID  | Recorded At         | Session Time | Description                 |
    |-----|---------------------|--------------|-----------------------------|
    | 1   | 2023-10-27 10:05:00 | 30 min       | Routine surveillance flight |
    | 2   | 2023-10-27 11:15:00 | 30 min       | Extended patrol             |
    -----------------------------------------------------------------------
    ```
    d. Select a drone with no prior usage.
    e. System displays: "No usage logs found for drone SN002."

4.  **Verification:**
    *   Check the drone's details (e.g., via a "List Drones" feature) to confirm updated `currentUsageTime` and `status`.
    *   (Optional) Inspect the database to verify `usage_log` table entries and `drone` table updates.

---

## 8. Observations

### 8.1. Technical Observations

1.  **Domain-Driven Design:** The `Drone` aggregate correctly encapsulates the logic for recording usage, managing its `currentUsageTime`, its collection of `UsageLog`s, and its `status` based on usage. This keeps the domain model rich and business rules co-located with the data they affect.
2.  **Entity vs. Value Object:** `UsageLog` is treated as an Entity within the `Drone` aggregate, as it has its own identity (Record ID) and is part of a collection that changes over time.
3.  **Data Integrity:** Business rules (e.g., only record on active drones, positive usage time) are enforced at multiple levels (UI hints, application service validation, domain invariants) to ensure data integrity.
4.  **Automatic State Transitions:** The automatic change of drone status to `NEEDS_MAINTENANCE` upon reaching the threshold is a critical piece of domain logic handled effectively within the aggregate.

### 8.2. Possible Improvements

1.  **Pagination for Usage Logs:** For drones with a very long history of usage, displaying all logs at once might be inefficient. Implementing pagination for the "List Usage Logs" feature would be beneficial.
2.  **Date Range Filtering for Usage Logs:** Allow users to filter usage logs for a specific drone by a start and end date.
3.  **Export Usage Logs:** Provide functionality to export usage logs for a drone (e.g., to CSV or PDF) for external analysis or reporting.
4.  **Summary Statistics:** Display summary usage statistics (e.g., total usage this week/month, average session length) for a drone.
5.  **Real-time vs. Post-flight Recording:** Clarify if usage is intended to be recorded in near real-time or if it's typically a post-flight data entry. The current design supports post-flight entry well. For real-time, different considerations might apply (e.g., "start flight session", "end flight session").