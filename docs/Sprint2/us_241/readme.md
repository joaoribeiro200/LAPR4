# US241 - Add drone to the inventory

## 1. Context

This User Story outlines the procedure for a Drone Tech to incorporate new, individual drones of a pre-existing type (DroneModel) into the system's inventory. A unique serial number must be recorded for each drone. Additionally, the system needs to facilitate a bootstrap mechanism for populating the inventory with initial drone instances.

### 1.1 List of Issues (Mapping to GitHub Issue Structure)

**Analysis & Design:**
*   **Analysis:**
    *   Define the process by which a Drone Tech can register a new drone instance within the system.
    *   Identify the essential attributes for a drone instance, primarily its unique serial number and a clear reference to an existing `DroneModel`.
    *   Establish how an existing `DroneModel` will be identified by the user (e.g., through its designated model name).
    *   Ensure that the system rigorously validates the uniqueness of each drone's serial number.
    *   Determine and set the default initial status for any newly added drone (e.g., "ACTIVATED").
    *   Clarify the mechanism through which the bootstrap process will leverage this functionality to pre-load drone instances into the system.
*   **Design:**
    *   Map out the interaction flow between the User Interface (UI), Application Controller, Domain entities/services, and the Repository layer for the drone addition process.
    *   Design the `Drone` domain entity, ensuring it includes attributes for its serial number (preferably as a `SerialNumber` Value Object), its associated `DroneModel`, and its current status (represented by a `DroneStatus` Enum).
    *   Design the `SerialNumber` Value Object to encapsulate the serial number string and incorporate any necessary validation logic.
    *   Ensure the domain model is capable of creating new drone instances with robust validation for all attributes, particularly focusing on the uniqueness of the serial number and the verified existence of the referenced `DroneModel`.
    *   Design the method for the bootstrap process to create and persist initial drone instances.

**Implementation:**
*   Develop the User Interface component (e.g., `AddDroneToInventoryUI`) that enables the Drone Tech to input the necessary drone details, such as serial number and model name.
*   Implement the Application Controller (e.g., `AddDroneToInvetoryController`) to manage and orchestrate the entire drone addition process.
*   Implement the `Drone` domain entity and its associated `SerialNumber` Value Object, including their constructors and relevant validation logic.
*   Implement the Repository (e.g., `DroneRepository`) responsible for persisting `Drone` entities and for checking the uniqueness of serial numbers.
*   Implement the `DroneModelRepository` to facilitate the retrieval of existing `DroneModel`s.
*   Develop the bootstrap mechanism that will create and persist initial drone instances by utilizing the established services and logic.

**Testing:**
*   Formulate comprehensive test cases, including:
    *   Successfully adding a new drone with a unique serial number and a valid, existing drone model.
    *   Attempting to add a drone with a serial number that already exists within the inventory.
    *   Attempting to add a drone that references a `DroneModel` name not currently registered in the system.
    *   Verifying that the initial status of a newly added drone is correctly set.
    *   Confirming the successful persistence of the drone instance.
    *   Testing the bootstrap process for correctly adding drones.

---

## 2. Requirements

**US241** - As a Drone Tech, I want to add drones of an existing type to inventory. For each drone the serial number has to be stored. This must also be achieved by a bootstrap process.

**Acceptance Criteria:**
1.  A Drone Tech must be able to input a unique serial number for each new drone being added.
2.  A Drone Tech must be able to specify the existing `DroneModel` (identified by its name or code) to which the new drone belongs.
3.  The system must perform a validation to ensure that the specified `DroneModel` exists within its records. If the model is not found, an appropriate error message must be displayed.
4.  The system must validate that the provided serial number is unique across all drones in the inventory. Any attempt to add a drone with a serial number that already exists must result in an error message.
5.  The system must persist the new drone instance, establishing a link to the specified `DroneModel` and storing its unique serial number.
6.  Newly added drones are to be assigned an "ACTIVATED" status by default.
7.  The functionality for adding drones to the inventory must also be accessible via a bootstrap process to facilitate initial system setup with pre-defined drones.

**Dependencies/References:**
*   **US240 Create Drone Model:** A `DroneModel` must be created and registered in the system before any `Drone` instance of that specific model can be added to the inventory.
*   **System Specifications (Section 3):** General system behavior concerning drones and inventory management practices.
*   **User Story Description:** "As a Drone Tech, I want to add drones of an existing type to inventory. For each drone the serial number has to be stored. This must also be achieved by a bootstrap process."

---

## 3. Analysis

### 3.1. Domain Model (DM)

The central domain entity for this user story is the `Drone`. It represents a distinct, individual drone unit within the inventory.

*   **`Drone` Entity:**
    *   `id`: A unique identifier for the drone entity itself (e.g., a Long value, typically auto-generated by the persistence mechanism).
    *   `serialNumber`: A `SerialNumber` Value Object, which represents the unique serial number assigned by the manufacturer to this specific drone. This attribute must be unique across all drone instances.
    *   `model`: A reference to an existing `DroneModel` aggregate. This association defines the type, characteristics, and capabilities of the drone.
    *   `status`: A `DroneStatus` Enum (e.g., `ACTIVATED`, `DEACTIVATED`, `MAINTENANCE`). New drones will default to the `ACTIVATED` status upon creation.

*   **`SerialNumber` Value Object:**
    *   `serialNumber`: A String that stores the textual representation of the drone's serial number. This value object will include validation to ensure it is not empty.

*   **`DroneModel` Entity (Referenced):**
    *   This entity is defined as part of US240. For the purposes of US241, it is primarily referenced by its unique `modelName` (a String) to link an individual `Drone` instance to its specific type.

*   **`DroneStatus` Enum:**
    *   This enumeration defines the possible lifecycle states of a drone, such as `ACTIVATED`, `DEACTIVATED`, or `MAINTENANCE`.

---

## 4. Design

| Interaction ID | Question: What class/component is responsible for?                                     | Answer                                                                      |
|----------------|----------------------------------------------------------------------------------------|-----------------------------------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech for data input (serial number, model name)?         | `AddDroneToInventoryUI`                                                     |
|                | ...activating the UI (e.g., from a menu)?                                              | `AddDroneToInventoryAction` (or a similar action class)                     |
| Step 2         | ...coordinating the overall use case flow?                                             | `AddDroneToInvetoryController`                                              |
|                | ...validating input data for basic format and rules, possibly via a DTO?               | `AddDroneToInventoryUI` and/or `DroneDTO`                                   |
|                | ...authorizing the user to perform this action?                                        | `AddDroneToInvetoryController` (utilizing an `AuthorizationService`)        |
|                | ...verifying the existence of the specified `DroneModel`?                              | `AddDroneToInvetoryController` (by querying the `DroneModelRepository`)     |
|                | ...verifying the uniqueness of the provided serial number?                             | `AddDroneToInvetoryController` (by querying the `DroneRepository`)          |
|                | ...creating the `Drone` domain object (including its `SerialNumber` VO and default status)? | `DroneDTOParser` (invoked by `AddDroneToInvetoryController`), which in turn uses the `Drone` constructor. |
| Step 3         | ...persisting the newly created `Drone` entity?                                        | `DroneRepository` (e.g., an implementation like `JpaDroneRepository`)       |
| Step 4         | ...handling the bootstrap process for adding initial drone instances?                  | A dedicated `BootstrapService` or `DataLoader` component, which would likely reuse the `AddDroneToInvetoryController` or a similar application-level service. |

### 4.1. Realization

#### System Sequence Diagram (SSD)

**(Actor: Drone Tech)**
1.  The Drone Tech initiates the process to add a new drone to the inventory.
2.  The System prompts the Drone Tech to enter the drone's serial number and its model name.
3.  The Drone Tech provides these required details.
4.  The System validates the submitted data, which includes checking if the specified `DroneModel` exists and confirming that the serial number is unique.
5.  If all validations pass, the System creates and persists the new drone instance, assigning it an "ACTIVATED" status.
6.  The System then confirms the successful addition to the Drone Tech or reports any validation errors encountered.

![US241 - System Sequence Diagram](png/system-sequence-diagram/us-241-ssd.png)
*(Placeholder for SSD image)*


#### Class Diagram

Key classes involved in this user story:
*   `AddDroneToInventoryUI`: A Command Line Interface (CLI) component that handles direct user interaction for inputting drone details.
*   `AddDroneToInventoryAction`: An Action class responsible for invoking the `AddDroneToInventoryUI`.
*   `AddDroneToInvetoryController`: An Application Layer component that orchestrates the entire drone addition process, including authorization, validation, and coordination with repositories and domain object creation.
*   `DroneDTO`: A Data Transfer Object used to carry drone-related data (serial number, model name, status) between the UI and the Controller.
*   `DroneDTOParser`: An Application Layer utility responsible for converting a `DroneDTO` into a `Drone` domain entity, potentially including fetching the associated `DroneModel`.
*   `Drone`: The Domain Entity representing an individual drone. It contains a `SerialNumber`, a reference to a `DroneModel`, and its `DroneStatus`. Its constructor is responsible for setting the default status.
*   `SerialNumber`: A Domain Value Object that represents and validates the drone's serial number.
*   `DroneModel`: A Domain Entity (referenced from another US) that represents the type or model of the drone.
*   `DroneRepository`: An Infrastructure Layer Interface defining the contract for `Drone` persistence and querying (e.g., finding a drone by its serial number).
*   `DroneModelRepository`: An Infrastructure Layer Interface defining the contract for `DroneModel` querying (e.g., finding a drone model by its name).
*   `JpaDroneRepository`: An Infrastructure Layer class providing a JPA-based implementation for `Drone` persistence.
*   `BootstrapDrones` (Conceptual): An Application or Infrastructure component responsible for loading initial drone instances into the system during application startup.

![US241 - Class Diagram](png/class-diagram/us-241-class-diagram.png)
*(Placeholder for Class Diagram image)*

---

## 5. Implementation

1.  **UI Layer (`AddDroneToInventoryUI`):**
    *   This component will prompt the Drone Tech to enter the serial number for the new drone.
    *   It will also prompt the Drone Tech to enter the model name of the drone, which must correspond to an already existing `DroneModel`.
    *   The collected serial number and model name will be packaged into a `DroneDTO` (e.g., `new DroneDTO(serialNumber, modelName, "activated")`).
    *   The `AddDroneToInvetoryController.addDroneToInventory(dto)` method will be invoked with this DTO.
    *   The UI will then display a success message, including details of the added drone, or an error message if any validation fails (e.g., model not found, duplicate serial number). It should handle exceptions like `IllegalArgumentException` and `IntegrityViolationException`.

2.  **Application Layer (`AddDroneToInvetoryController`):**
    *   This controller receives the `DroneDTO` from the UI.
    *   It performs an authorization check to ensure the user has the necessary role (e.g., `DRONE_TECH`).
    *   It uses the `DroneModelRepository.findByName(dto.getModelName())` method to verify that the specified drone model exists. If the model is not found, an `IllegalArgumentException` is thrown.
    *   It then uses `DroneRepository.findBySerialNumber(dto.getSerialNumber())` to check if the provided serial number is already in use. If it exists, an `IllegalArgumentException` is thrown.
    *   If all validations are successful, the controller utilizes `DroneDTOParser.valueOf(dto)` to convert the `DroneDTO` into a `Drone` domain entity. The parser is responsible for creating the `SerialNumber` Value Object and fetching the correct `DroneModel` (using the `DroneModelRepository` it was initialized with) to be passed to the `Drone` constructor.
    *   The constructor of the `Drone` entity initializes the new drone with the provided `SerialNumber`, `DroneModel`, and sets its status to `DroneStatus.ACTIVATED` by default.
    *   The controller then calls `droneRepository.save(droneEntity)` to persist the new drone.
    *   Finally, the saved `Drone` entity is converted back into a `DroneDTO` (using `saved.toDTO()`) and returned to the UI for display.

3.  **Domain Layer:**
    *   **`Drone` Entity:**
        *   The constructor `Drone(final SerialNumber serialNumber, final DroneModel model)` will:
            *   Validate that the `model` argument is not null.
            *   Assign the provided `serialNumber` and `model` to the entity's attributes.
            *   Set `this.status = DroneStatus.ACTIVATED`.
    *   **`SerialNumber` Value Object:**
        *   The constructor `SerialNumber(final String serialNumber)` will validate that the input string is not empty and not null.
        *   It will implement `equals()` and `hashCode()` methods based on the serial number string for proper comparison and use in collections.

4.  **Persistence Layer (e.g., `JpaDroneRepository` implementing `DroneRepository`):**
    *   This layer implements the `DroneRepository` interface.
    *   It includes a method `Optional<Drone> findBySerialNumber(String serialNumber)` to support the crucial uniqueness check for serial numbers.
    *   It also provides a `Drone save(Drone drone)` method to persist new drone entities or update existing ones. The underlying JPA mapping should ensure that the `serialNumber` field is constrained to be unique in the database.

5.  **Bootstrap Process:**
    *   A dedicated component (e.g., a `DataLoader` or `BootstrapDrones` service, executed during application startup) will be responsible for reading predefined drone configurations. These configurations could be sourced from a properties file, a JSON file, or be hardcoded. Each configuration must specify a serial number and a model name.
    *   For each predefined drone, this bootstrap component will typically create a `DroneDTO` and then invoke the `AddDroneToInvetoryController.addDroneToInventory(dto)` method. This approach ensures that all business rules, validations, and persistence logic are consistently applied, just as they would be for drones added via the UI.

---

## 6. Integration/Demonstration

1.  Ensure that the `AddDroneToInventoryAction` (or an equivalent menu option) is accessible to users who have the Drone Tech role.
2.  **Scenario 1: Successful Drone Addition**
    *   The Drone Tech executes the action to add a new drone.
    *   They enter a unique serial number (e.g., "SN001").
    *   They enter the name of an existing `DroneModel` (e.g., "SkyScout_v1").
    *   Verify that the system displays a success message, which includes the provided serial number, model name, and confirms the status as "ACTIVATED".
    *   Verify (e.g., by using a "List Drones" feature if available, or by a direct database check) that the drone has been correctly persisted.
3.  **Scenario 2: Attempt to Add Drone with Non-Existent Model**
    *   The Drone Tech executes the action to add a new drone.
    *   They enter a unique serial number (e.g., "SN002").
    *   They enter a model name that does not correspond to any existing `DroneModel` (e.g., "NonExistentModel99").
    *   Verify that the system displays an appropriate error message (e.g., "Drone model not found: NonExistentModel99").
4.  **Scenario 3: Attempt to Add Drone with Duplicate Serial Number**
    *   First, successfully add a drone (e.g., "SN001" with model "SkyScout_v1").
    *   The Drone Tech executes the action to add a new drone again.
    *   They enter the same serial number used previously ("SN001").
    *   They enter any existing model name.
    *   Verify that the system displays an appropriate error message indicating the duplication (e.g., "Drone with serial number SN001 already exists").
5.  **Bootstrap Verification:**
    *   Configure the bootstrap process with a predefined list of sample drones, each with a serial number and a valid model name.
    *   Start the application.
    *   Verify that all drones defined in the bootstrap configuration have been successfully added to the inventory. This can be checked by listing the drones or by inspecting the database. Ensure that these bootstrapped drones have the "ACTIVATED" status.

---

## 7. Observations

*   The uniqueness of the `serialNumber` is a critical constraint. This is enforced at the application level by the `AddDroneToInvetoryController` and should also be reinforced at the database level through unique constraints for data integrity. The controller's check provides a more immediate and user-friendly error message.
*   The existence of the referenced `DroneModel` is a fundamental prerequisite for adding a drone. This is validated by the controller through interaction with the `DroneModelRepository`.
*   The initial status of any newly added drone is consistently set to `ACTIVATED` within the `Drone` entity's constructor, ensuring a uniform starting state.
*   The `DroneDTOParser` plays a vital role in facilitating the conversion from the `DroneDTO` (used by the UI and controller) to the `Drone` domain entity. It encapsulates the logic for instantiating the `SerialNumber` Value Object and associating the correct `DroneModel`.
*   The bootstrap process should leverage the existing application controller or service layer logic. This ensures consistency in how drones are created and validated, whether they are added manually or through the initial setup.
*   Error handling in the `AddDroneToInventoryUI` should correctly catch and present exceptions thrown by the controller, such as `IllegalArgumentException` for business rule violations. The handling of `IntegrityViolationException` provides a fallback for database constraint issues that might not be caught at the application level.

---