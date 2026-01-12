# US 321 - Add Maintenance Type

## 1. Context

This user story enables a Drone Tech to add a new maintenance type to the system. Maintenance types are global and apply to all drone models. Each maintenance type can specify whether it resets the drone's usage time and may include a description.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can add a new maintenance type.
- Ensure the system enforces unique names for maintenance types.
- Ensure the system allows specifying if the maintenance type resets usage time.
- Ensure the system allows an optional description for the maintenance type.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports creating and persisting maintenance types.

**Implementation:**
- Implement the `RegisterMaintenanceTypeUI`, `RegisterMaintenanceTypeController`, and repository methods.
- Ensure the `MaintenanceType` domain class supports creation and validation.
- Ensure the DTO and printer classes are available for listing and displaying maintenance types.

**Test:**
- Unit tests for `MaintenanceType`

---

## 2. Requirements

**US321** - As a Drone Tech, I want to add a maintenance type.

**Acceptance Criteria:**
- The system must allow a Drone Tech to add a new maintenance type with a unique name.
- The maintenance type must have a name, a flag indicating if it resets usage time, and an optional description.
- The system must prevent duplicate maintenance type names.
- The maintenance type applies to all drone models.
- The user must be informed if the name is already in use or if required fields are missing.

**Dependencies/References:**
- None specific, but relies on the existence of the Drone Tech role and the maintenance type management infrastructure.

**Client clarifications:**

No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`MaintenanceType`**: Represents a type of maintenance, with a unique name, optional description, and a flag for resetting usage time.

![Domain model](png\domain-model\us321-domain-model.png)
---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech?                                           | `RegisterMaintenanceTypeUI`                       |
|                | ...activating the UI from the menu?                                           | `RegisterMaintenanceTypeAction`                   |
| Step 2         | ...coordinating the overall use case?                                         | `RegisterMaintenanceTypeController`               |
|                | ...validating inputs (e.g., unique name, required fields)?                    | `RegisterMaintenanceTypeController` / `MaintenanceType` (Domain) |
| Step 3         | ...persisting the new maintenance type?                                       | `MaintenanceTypeRepository` (via Controller)      |
| Step 4         | ...representing the maintenance type for display?                             | `MaintenanceTypeDTO`, `MaintenanceTypePrinter`    |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US321 - System Sequence Diagram](png/system-sequence-diagram/us321-ssd.png)

#### Class Diagram

![US321 - Class Diagram](png/class-diagram/us321-class-diagram.png)

### 4.2. Acceptance Tests

From `MaintenanceTypeTest.java`:

**Verifies successful creation of MaintenanceType with valid arguments**
```java
@Test
void ensureMaintenanceTypeCanBeCreatedWithValidData() {
    String name = "Battery Replacement";
    String description = "Replace battery";
    Boolean resetsUsageTime = Boolean.TRUE;

    MaintenanceType maintenanceType = new MaintenanceType(name, description, resetsUsageTime);

    assertNotNull(maintenanceType, "MaintenanceType should be created successfully.");
    assertEquals(name, maintenanceType.getName(), "Name should match the provided value.");
    assertEquals(description, maintenanceType.getDescription(), "Description should match the provided value.");
    assertEquals(resetsUsageTime, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should match the provided value.");
}
```

**Verifies MaintenanceType constructor throws exception for null name**
```java
@Test
void ensureMaintenanceTypeCannotBeCreatedWithNullName() {
    Boolean resetsUsageTime = Boolean.TRUE;

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new MaintenanceType(null,  "Replace battery", resetsUsageTime);
    });
    assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage());
}
```

**Verifies MaintenanceType constructor throws exception for empty name**
```java
@Test
void ensureMaintenanceTypeCannotBeCreatedWithEmptyName() {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new MaintenanceType("", "Description", Boolean.FALSE);
    });
    assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage());
}
```

**Verifies MaintenanceType constructor throws exception for blank name**
```java
@Test
void ensureMaintenanceTypeCannotBeCreatedWithBlankName() {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new MaintenanceType("   ", "Description", Boolean.FALSE);
    });
    assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage(), "Blank name should be treated as empty after trim.");
}
```

**Verifies MaintenanceType constructor throws exception for null resetsUsageTime**
```java
@Test
void ensureResetsUsageTimeIsMandatoryOnCreation() {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new MaintenanceType("Valid Name", "Desc", null);
    });
    assertEquals("MaintenanceType resetsUsageTime cannot be null", exception.getMessage());
}
```

**Verifies sameAs compares names case-insensitively for business equality**
```java
@Test
void ensureSameAsComparesByNameForBusinessEqualityAndIsCaseInsensitive() {
    MaintenanceType type1 = new MaintenanceType("CHECKUP", "General checkup", Boolean.FALSE);
    MaintenanceType type2 = new MaintenanceType("checkup", "Another checkup description", Boolean.TRUE); // Different case
    MaintenanceType type3 = new MaintenanceType("REPAIR", "General repair", Boolean.FALSE);

    assertTrue(type1.sameAs(type2), "sameAs should be true for same name, different case.");
    assertFalse(type1.sameAs(type3), "sameAs should be false for different names.");
    assertFalse(type1.sameAs(new Object()), "sameAs should be false for different object types.");
    assertFalse(type1.sameAs(null), "sameAs should be false for null comparison.");
}
```

**Verifies changeName updates name correctly**
```java
@Test
void ensureChangeNameUpdatesNameCorrectly() {
    MaintenanceType maintenanceType = new MaintenanceType("Old Name", "Desc", true);
    String newName = "New Valid Name";
    maintenanceType.changeName(newName);
    assertEquals(newName, maintenanceType.getName(), "Name should be updated by changeName.");
}
```

**Verifies changeDescription updates description correctly**
```java
@Test
void ensureChangeDescriptionUpdatesDescriptionCorrectly() {
    MaintenanceType maintenanceType = new MaintenanceType("Name", "Old Description", true);
    String newDescription = "New Valid Description";
    maintenanceType.changeDescription(newDescription);
    assertEquals(newDescription, maintenanceType.getDescription(), "Description should be updated by changeDescription.");
}
```

**Verifies changeResetsUsageTime updates flag correctly**
```java
@Test
void ensureChangeResetsUsageTimeUpdatesFlagCorrectly() {
    MaintenanceType maintenanceType = new MaintenanceType("Name", "Desc", true);
    maintenanceType.changeResetsUsageTime(Boolean.FALSE);
    assertEquals(Boolean.FALSE, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should be updated by changeResetsUsageTime.");

    maintenanceType.changeResetsUsageTime(Boolean.TRUE);
    assertEquals(Boolean.TRUE, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should be updated again.");
}
```

---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.drones` package):**
   - `RegisterMaintenanceTypeUI`: Handles user interaction for:
     - Reading the maintenance type name (non-empty)
     - Reading the optional description
     - Reading whether the maintenance type resets usage time (y/n)
     - Displays success/error messages
   - `RegisterMaintenanceTypeAction`: Integrates the UI into the main menu (`MainMenu.java` under "Drone Management")

2. **Application Layer (`com.shodrone.dronemanagement.application` package):**
   - `RegisterMaintenanceTypeController`:
     - `registerMaintenanceType(String name, String description, Boolean resetsUsageTime)`:
       - Validates user authorization (must be `POWER_USER` or `DRONE_TECH`)
       - Creates new `MaintenanceType` instance
       - Saves to repository
       - Returns the created maintenance type

3. **Domain Layer:**
   - `com.shodrone.dronemanagement.domain.MaintenanceType`: Entity representing a maintenance type with:
     - `id`: Unique identifier (auto-generated)
     - `name`: Unique name (trimmed, non-empty)
     - `description`: Optional description
     - `resetsUsageTime`: Boolean flag indicating if maintenance resets usage time
     - Methods for changing properties (`changeName`, `changeDescription`, `changeResetsUsageTime`)
     - Business equality comparison (`sameAs`) based on case-insensitive name
   - `com.shodrone.dronemanagement.dto.MaintenanceTypeDTO`: Data transfer object for displaying maintenance types
   - `com.shodrone.presentation.drones.MaintenanceTypePrinter`: Formats maintenance type information for display

4. **Persistence Layer:**
   - `MaintenanceTypeRepository`: Used by `RegisterMaintenanceTypeController` to:
     - Save new maintenance types
     - Find maintenance types by name (case-insensitive)
     - Find maintenance types by ID

---

## 6. Integration/Demonstration

1. Ensure the `RegisterMaintenanceTypeAction` is correctly registered in `MainMenu.java` within the `buildDroneModelMenu()` method:
   ```java
   // In MainMenu.java
   private Menu buildDroneModelMenu() {
       final Menu menu = new Menu("🚁 Drone Management");
       // ... other items
       menu.addItem(MAINTENANCE_TYPE_CREATION_OPTION, "➕ Register new maintenance type", new RegisterMaintenanceTypeAction());
       // ... other items
       return menu;
   }
   ```

2. To demonstrate, a Drone Tech or Power User would:
   a. Log in with appropriate permissions (`DRONE_TECH` or `POWER_USER`).
   b. Navigate to "🚁 Drone Management" -> "➕ Register new maintenance type".
   c. The UI (`RegisterMaintenanceTypeUI`) will:
      - Prompt for a maintenance type name (required)
      - Prompt for an optional description
      - Ask if the maintenance type resets usage time (y/n)
   d. The system will:
      - Validate the input (non-empty name, valid boolean for resetsUsageTime)
      - Check for duplicate names (case-insensitive)
      - Create and persist the new maintenance type
      - Display success or error message

3. The result can be verified by:
   a. Using "📋 List maintenance types" (`ListMaintenanceTypeAction`), which should display the newly added maintenance type
   b. Inspecting the database table `maintenance_type` to confirm the entry was created
   c. Attempting to create another maintenance type with the same name (should fail with "That name is already in use")

---

## 7. Observations

- The `RegisterMaintenanceTypeController` orchestrates the use case, handling authorization checks and delegating domain logic to the `MaintenanceType` entity.
- The `RegisterMaintenanceTypeUI` provides a step-by-step guided process for the user, with clear prompts and error handling.
- Domain logic, such as name validation and trimming, is correctly placed within the `MaintenanceType` entity.
- The `MaintenanceType` entity implements business equality (`sameAs`) based on case-insensitive name comparison, ensuring uniqueness at the domain level.
- The `MaintenanceTypeDTO` and `MaintenanceTypePrinter` classes are used for displaying maintenance types in the UI, with proper handling of null/empty descriptions.
- The repository layer enforces uniqueness constraints at the database level through the `@Column(unique = true)` annotation on the name field.
- Error handling is implemented at multiple levels:
  - UI layer catches and displays user-friendly messages for `IntegrityViolationException` (duplicate names)
  - Controller layer validates user authorization
  - Domain layer validates business rules (non-empty name, non-null resetsUsageTime)
- The implementation follows the SOLID principles:
  - Single Responsibility: Each class has a clear, focused purpose
  - Open/Closed: The system is open for extension (new maintenance types) but closed for modification
  - Interface Segregation: Clean interfaces between layers
  - Dependency Inversion: High-level modules depend on abstractions

---