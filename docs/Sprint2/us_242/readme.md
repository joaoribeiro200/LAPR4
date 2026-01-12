# US242 - Remove drone from the inventory

## 1. Context

This User Story outlines the procedure for a Drone Tech to remove a drone from the system's active inventory. A key requirement is that the reason for removal and the date of this action must be recorded.

### 1.1 List of Issues (Mapping to GitHub Issue Structure)

**Analysis & Design:**
*   **Analysis:**
    *   Determine the method for a Drone Tech to select a specific drone for removal, such as selection from a displayed list.
    *   Define how the Drone Tech will input the reason for removing the drone.
    *   Specify the storage mechanism for the removal reason and date. Two main approaches are considered:
        *   Modifying the `Drone` entity to include attributes like `removalReason` and `removalDate`, and updating its status to a "REMOVED" state (a soft delete).
        *   Creating a distinct `DroneRemovalLog` entity. This log would store details like `droneSerialNumber`, `droneModelName`, `removalReason`, and `removalDate`. The `Drone` entity would then be permanently deleted from the active inventory. The latter approach is favored for this design to more accurately reflect the "remove ... from inventory" intent.
    *   The date of removal should automatically be set to the system's current date when the operation is performed.
    *   It's crucial that a removed drone no longer appears in any listings of active or available drones.
    *   Address the scenario where an attempt is made to remove a drone that does not exist in the inventory.
*   **Design:**
    *   Outline the user interaction: The UI will list drones, allow the user to make a selection, prompt for a removal reason, and then the Controller will manage the logging and deletion process.
    *   Design the `DroneRemovalLog` domain entity with the following attributes:
        *   `id`: A unique identifier for each log entry.
        *   `droneSerialNumber`: The serial number of the drone that was removed (as a String or `SerialNumber` Value Object).
        *   `droneModelName`: The model name of the removed drone (as a String, captured prior to deletion).
        *   `reasonForRemoval`: The textual reason provided by the Drone Tech.
        *   `removalDate`: The date the removal took place (e.g., using `java.time.LocalDate`).
        *   `removedByUsername`: (Recommended for audit purposes) The username of the Drone Tech who executed the removal.
    *   Design the `DroneRemovalLogRepository` for persisting these `DroneRemovalLog` entities.
    *   Refine the `RemoveDroneFromInventoryController` to:
        *   Accept the drone's unique identifier and the reason for its removal.
        *   Retrieve the drone's details (such as model name) before it is deleted.
        *   Create and save a new `DroneRemovalLog` entry.
        *   Delete the `Drone` entity from the `DroneRepository`.
    *   Adjust the `RemoveDroneFromInventoryUI` to:
        *   Display a list of drones from which the user can select.
        *   After a drone is selected, prompt the user to enter the reason for removal.
        *   Transmit the selected drone's identifier and the provided reason to the controller.

**Implementation:**
*   Develop or update the `RemoveDroneFromInventoryUI` to display a list of drones, enable selection, and prompt for and collect the reason for removal.
*   Develop or update the `RemoveDroneFromInventoryController` to:
    *   Accept the drone identifier (e.g., `SerialNumber`) and the removal reason.
    *   Fetch the `Drone` to confirm its existence and to obtain necessary details (like the model name for the log).
    *   Instantiate a `DroneRemovalLog` with the drone's serial number, model name, the provided reason, and the current date.
    *   Persist this `DroneRemovalLog` entry using the `DroneRemovalLogRepository`.
    *   Remove the `Drone` from the inventory using the `DroneRepository.delete()` method.
*   Implement the `DroneRemovalLog` domain entity.
*   Implement the `DroneRemovalLogRepository`.
*   Ensure that user authorization is appropriately handled.

**Testing:**
*   Formulate test cases covering:
    *   The successful removal of a drone, verifying its absence from the active inventory and the creation of a removal log entry with the correct reason and date.
    *   An attempt to remove a drone that is not present in the inventory.
    *   Confirmation that a removed drone is no longer included in lists of active drones.
    *   The ability to cancel the removal process.

---

## 2. Requirements

**US242** - As a Drone Tech, I want to remove a specific drone from the inventory. The reason for removal and the date must be stored.

**Acceptance Criteria:**
1.  A Drone Tech must have the ability to view a list of drones currently in the inventory to choose one for removal.
2.  Upon selecting a drone, the Drone Tech must be prompted to provide a reason for its removal.
3.  The system is required to store the reason for removal as entered by the user.
4.  The system must also record the date of the removal, using the current system date.
5.  After a successful removal, the specified drone must cease to be part of the active inventory (e.g., it is physically deleted or its status is updated to reflect inactivity).
6.  If an attempt is made to remove a drone that cannot be located (e.g., by its serial number), the system must display an appropriate error message.
7.  The successful completion of the removal operation must be confirmed to the user.

**Dependencies/References:**
*   **US241 Add drone to the inventory:** Drones need to have been added to the inventory before they can be removed.
*   **User Story Description:** "As a Drone Tech, I want to remove a specific drone from the inventory. The reason for removal and the date must be stored."

---

## 3. Analysis

### 3.1. Domain Model (DM)

The key domain entities and value objects involved in this process include:

*   **`Drone` Entity (Target for removal):**
    *   `serialNumber`: A `SerialNumber` Value Object, used for unique identification.
    *   `model`: A reference to a `DroneModel`, whose name may be logged for historical data.
    *   Other attributes as previously defined.
    *   This entity will be expunged from the active inventory.

*   **`SerialNumber` Value Object:**
    *   `serialNumber`: A String representing the serial number.

*   **`DroneRemovalLog` Entity (New):**
    *   `id`: A Long value serving as the auto-generated Primary Key for the log entry.
    *   `droneSerialNumber`: A String that stores the serial number of the drone that was removed.
    *   `droneModelName`: A String that stores the model name of the removed drone, providing historical context.
    *   `reasonForRemoval`: A String detailing the reason for removal as provided by the Drone Tech.
    *   `removalDate`: A `java.time.LocalDate` (or equivalent) indicating the date the removal took place.
    *   `removedByUsername`: An optional String field for storing the username of the Drone Tech who performed the removal, enhancing auditability.

---

## 4. Design

| Interaction ID | Question: What class/component is responsible for?                                       | Answer                                                                 |
|----------------|------------------------------------------------------------------------------------------|------------------------------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech to display a list of drones and capture their selection?| `RemoveDroneFromInventoryUI`                                           |
|                | ...initiating the user interface for this operation?                                     | `RemoveDroneFromInventoryAction`                                       |
| Step 2         | ...prompting for and collecting the textual reason for the drone's removal?              | `RemoveDroneFromInventoryUI`                                           |
| Step 3         | ...orchestrating the overall flow of the removal use case?                               | `RemoveDroneFromInventoryController`                                   |
|                | ...verifying the user's authorization to perform this action?                            | `RemoveDroneFromInventoryController` (utilizing `AuthorizationService`)|
|                | ...retrieving the drone targeted for removal (to confirm its existence and get log details)?| `RemoveDroneFromInventoryController` (using `DroneRepository`)         |
|                | ...creating the `DroneRemovalLog` domain object (populated with reason, date, and drone details)?| `RemoveDroneFromInventoryController` (or a delegated service)        |
| Step 4         | ...persisting the newly created `DroneRemovalLog` entry?                                 | `DroneRemovalLogRepository`                                            |
| Step 5         | ...deleting the `Drone` from the active inventory records?                               | `RemoveDroneFromInventoryController` (using `DroneRepository.delete()`) |
| Step 6         | ...displaying confirmation messages upon success or error messages if issues arise?      | `RemoveDroneFromInventoryUI`                                           |

### 4.1. Realization

#### System Sequence Diagram (SSD)

**(Actor: Drone Tech)**
1.  The Drone Tech initiates the request to remove a drone from the inventory.
2.  The System responds by displaying a list of drones currently available.
3.  The Drone Tech selects a specific drone from this list.
4.  The System then prompts the Drone Tech to enter a reason for the removal.
5.  The Drone Tech provides the reason.
6.  The System proceeds to validate the existence of the selected drone, creates a new removal log entry (containing the reason and the current date), and then removes the drone from the active inventory.
7.  Finally, the System confirms to the Drone Tech that the removal was successful and the log entry has been created, or it reports any errors encountered during the process.

![US242 - System Sequence Diagram](png/system-sequence-diagram/us-242-ssd.png)
*(Placeholder for SSD image)*

#### Class Diagram

Key classes and their roles in this user story:
*   `RemoveDroneFromInventoryUI`: A Command Line Interface (CLI) component responsible for user interactions related to selecting a drone and providing the removal reason.
*   `RemoveDroneFromInventoryAction`: An Action class that triggers the display and execution of the `RemoveDroneFromInventoryUI`.
*   `RemoveDroneFromInventoryController`: An Application Layer component that orchestrates the entire removal process.
*   `ListDroneService`: An Application Service that may be used by the UI or Controller to obtain the list of drones for selection.
*   `Drone`: The Domain Entity representing the drone that is being removed from inventory.
*   `SerialNumber`: A Domain Value Object serving as the unique identifier for a drone.
*   `DroneRepository`: An Infrastructure Layer Interface providing methods for finding and deleting `Drone` entities.
*   `DroneRemovalLog`: A new Domain Entity designed to store detailed information about each drone removal.
*   `DroneRemovalLogRepository`: A new Infrastructure Layer Interface for persisting `DroneRemovalLog` entities.
*   `AuthorizationService`: A service used to ensure that the user performing the action has the necessary permissions.

![US242 - Class Diagram](png/class-diagram/us-242-class-diagram.png)
*(Placeholder for Class Diagram image)*

---

## 5. Implementation

1.  **UI Layer (`RemoveDroneFromInventoryUI`):**
    *   This component will use the `controller.listAllDrones()` method to display a numbered list of drones to the Drone Tech.
    *   It will then prompt the Drone Tech to select a drone from this list, typically by entering its corresponding number.
    *   **Crucial Enhancement:** After a drone is selected, the UI must prompt the Drone Tech to enter a textual reason for the removal.
    *   The UI will collect the `SerialNumber` of the selected drone and the entered `reason`.
    *   It will then invoke the `controller.removeDrone(serialNumber, reason)` method, passing these collected details.
    *   Finally, it will display appropriate success or error messages to the user based on the outcome of the operation.
    *   Modifications are necessary to integrate the step of asking for and collecting the removal `reason`.

2.  **Application Layer (`RemoveDroneFromInventoryController`):**
    *   **Crucial Enhancement:** The `removeDrone` method signature must be updated to `removeDrone(final SerialNumber sn, final String reason)` to accept the removal reason.
    *   The controller will ensure that the user performing the action is authorized (e.g., possesses the `DRONE_TECH` role). This might be handled implicitly through services like `ListDroneService` or needs explicit addition if authorization isn't covered elsewhere in the removal path.
    *   It will retrieve the target `Drone` using `droneRepository.findBySerialNumber(sn)`.
        *   If the drone is not found, an `IllegalArgumentException` will be thrown.
    *   The controller will capture necessary details from the retrieved `Drone` object, such as `drone.model().toDTO().getModelName()`, for logging purposes.
    *   A new `DroneRemovalLog` instance will be created and populated with the drone's serial number (`sn.serialNumber()`), the captured model name, the provided `reason`, the current system date (e.g., `java.time.LocalDate.now()`), and potentially the username of the logged-in user.
    *   This `DroneRemovalLog` entry will be persisted using `droneRemovalLogRepository.save(logEntry)`.
    *   Subsequently, the `Drone` will be deleted from the inventory using `droneRepository.delete(drone)`.
    *   The existing controller logic needs to be expanded to include handling the `reason` and the creation and saving of the `DroneRemovalLog`.

3.  **Domain Layer:**
    *   **`DroneRemovalLog` Entity (New):**
        *   This entity will have attributes for `id`, `droneSerialNumber`, `droneModelName`, `reasonForRemoval`, `removalDate`, and `removedByUsername`.
        *   It will include a constructor to initialize these fields.
        *   Basic getter methods will be provided for its attributes.
    *   **`Drone` Entity:** No modifications are required for the `Drone` entity itself if the approach of hard deletion combined with logging is adopted.

4.  **Persistence Layer:**
    *   **`DroneRepository`:** The existing `findBySerialNumber()` and `delete()` methods will be utilized.
    *   **`DroneRemovalLogRepository` (New):**
        *   This new interface will extend `DomainRepository<Long, DroneRemovalLog>`.
        *   It will define a `save(DroneRemovalLog log)` method to persist `DroneRemovalLog` entries.
        *   Optionally, methods for querying removal logs could be added if required by other system features.

---

## 6. Integration/Demonstration

1.  Ensure that the `RemoveDroneFromInventoryAction` is configured to be accessible to users with the Drone Tech role.
2.  **Scenario 1: Successful Drone Removal**
    *   Assume a drone (e.g., "SN123", model "AlphaBot") exists in the inventory.
    *   The Drone Tech executes the "Remove Drone" action.
    *   The UI displays "SN123" in the list of drones. The Drone Tech selects it.
    *   The UI prompts for a reason. The Drone Tech enters "Decommissioned - End of life".
    *   The system confirms that the removal was successful.
    *   Verification steps:
        *   Confirm that the drone "SN123" no longer appears in any list of active drones.
        *   Verify that a `DroneRemovalLog` entry exists for "SN123", containing the reason "Decommissioned - End of life" and the current date.
3.  **Scenario 2: Attempt to Remove a Non-Existent Drone** (Applicable if the UI allows direct serial number input; otherwise, this is naturally handled by selection from a list of existing drones)
    *   If the UI supports direct serial number input for removal: The Drone Tech enters a serial number that does not correspond to any drone in the inventory (e.g., "SN_GHOST").
    *   The system should display an error message, such as "No drone found with serial: SN_GHOST".
4.  **Scenario 3: Cancellation of Removal Process**
    *   The Drone Tech executes the "Remove Drone" action.
    *   The UI displays the list of drones.
    *   The Drone Tech selects an option to cancel the operation (e.g., by entering '0' or a similar designated input).
    *   Verify that the operation is indeed cancelled, and no drone is removed from the inventory or logged as removed.

---

## 7. Observations

*   The primary functional gap to address for full compliance with US242 is the collection and storage of the removal reason and date.
*   The introduction of the `DroneRemovalLog` entity and its associated repository is a key design decision to meet these requirements.
*   The user interface and controller logic need to be enhanced to manage the input of the removal reason and to orchestrate the creation of the log entry alongside the drone's deletion.
*   Consideration should be given to logging the username of the Drone Tech performing the removal to improve audit trails and accountability. This information can typically be sourced from the system's `AuthorizationService`.

---