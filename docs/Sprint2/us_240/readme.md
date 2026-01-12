# US 240 - Drone Model Creation

## 1. Context

This User Story describes the process for a Drone Tech to create a new drone model in the system. This includes defining the model's identifier and its behavior under various wind conditions, specifically its positional tolerance as a function of wind speed. The system must also support a bootstrap process for pre-loading initial drone models.

### 1.1 List of Issues (Mapping to GitHub Issue Structure)

**Analysis & Design:**
*   **Analysis:**
   *   Determine how a Drone Tech can register a new drone model.
   *   Define the necessary attributes for a drone model, including a unique identifier (e.g., model name/ID).
   *   Specify how the drone's behavior under wind (positional tolerance based on wind speed steps) will be captured and stored. The OCR document gives an example:
      *   wind <= 5 m/s -> 0 m tolerance
      *   5 < wind <= 7 m/s -> 0.3 m tolerance
      *   7 < wind <= 10 m/s -> 0.5 m tolerance
      *   10 < wind <= 15 m/s -> 0.8 m tolerance
      *   15 < wind m/s -> not safe to fly (implies a special state or very high tolerance)
   *   Ensure the system validates the uniqueness of the drone model identifier.
   *   Clarify how the "not safe to fly" condition is represented (e.g., a specific tolerance value, a flag).
   *   Consider how the bootstrap process will utilize this functionality to pre-load drone models.
*   **Design:**
   *   Define the interaction flow between the UI, Application Controller, Domain services/entities, and Repository for creating a drone model.
   *   Design the `DroneModel` domain entity, including attributes for its identifier and a structure to hold the wind tolerance data (e.g., a list of `WindToleranceStep` value objects or similar).
   *   Design the `WindToleranceStep` value object to encapsulate a wind speed range and its corresponding positional tolerance.
   *   Ensure the domain model supports creating a new drone model with validation for its attributes, especially the wind tolerance steps (e.g., non-overlapping, correctly ordered wind speeds).
   *   Design the mechanism for the bootstrap process to create initial drone models.

**Implementation:**
*   Implement the UI (e.g., `CreateDroneModelUI`) for the Drone Tech to input model details.
*   Implement the Application Controller (e.g., `CreateDroneModelController`) to orchestrate the creation process.
*   Implement the `DroneModel` domain entity and associated `WindToleranceStep` value object, including constructors and validation logic.
*   Implement the Repository (e.g., `DroneModelRepository`) for persisting `DroneModel` entities.
*   Implement the bootstrap mechanism to create and persist initial drone models using the defined services/logic.

**Testing:**
*   Define test cases for:
   *   Successfully creating a new drone model with valid data.
   *   Attempting to create a drone model with a non-unique identifier.
   *   Attempting to create a drone model with invalid wind tolerance data (e.g., overlapping wind speed ranges, negative tolerance).
   *   Verifying the "not safe to fly" condition.
   *   Verifying the persistence of the drone model.
   *   Testing the bootstrap process for drone models.

---

## 2. Requirements

**US240** - As a Drone Tech, I want to create a drone model in the system.

**Acceptance Criteria:**
1.  A Drone Tech must be able to specify a unique identifier (e.g., name or code) for the new drone model.
2.  The Drone Tech must be able to define the drone model's behavior under wind as a series of steps, where each step defines a wind speed range and the corresponding positional tolerance (e.g., in meters).
3.  The system must handle a special condition for wind speeds where the drone is considered "not safe to fly."
4.  The system must persist the new drone model, including its wind tolerance characteristics.
5.  The creation of drone models must also be achievable via a bootstrap process for initial system setup.
6.  The model identifier must be unique (case-insensitive check, if applicable, should be defined).
7.  Wind tolerance steps must be logical (e.g., wind speed ranges should be contiguous and non-overlapping, tolerances should be non-negative).

**Dependencies/References:**
*   **US241 Add drone to the inventory:** An actual drone instance added to inventory will be of a specific `DroneModel`.
*   **US253 Configuration of a drone's language:** A `DroneModel` will likely be associated with or support certain drone programming languages.
*   **System Specifications (Section 3):** The general behavior of drones and figures.
*   **Project Document page 14:** Specific description of US240.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The core domain entity is `DroneModel`. It encapsulates the properties of a type of drone, particularly its response to wind.

*   **`DroneModel` Entity:**
   *   `modelIdentifier`: A unique identifier for the drone model (e.g., String, or a dedicated Value Object like `ModelID`).
   *   `windToleranceProfile`: A list or ordered collection of `WindToleranceStep` objects that define its behavior.
*   **`WindToleranceStep` Value Object:**
   *   `maxWindSpeed`: The upper bound of the wind speed (m/s) for this step (e.g., 5, 7, 10, 15). The lower bound is implied by the previous step's `maxWindSpeed`.
   *   `positionalTolerance`: The positional deviation (m) allowed within this wind speed range (e.g., 0, 0.3, 0.5, 0.8).
   *   `isSafeToFly`: A boolean flag, or `positionalTolerance` could use a sentinel value (e.g., Double.POSITIVE_INFINITY or -1) to indicate "not safe to fly". If using a flag, the last step (`15 < wind`) would have `isSafeToFly = false`.

---

## 4. Design

| Interaction ID | Question: What class/component is responsible for?           | Answer                                       |
|----------------|--------------------------------------------------------------|----------------------------------------------|
| Step 1         | ...interacting with the Drone Tech for data input?           | `CreateDroneModelUI`                         |
|                | ...activating the UI (e.g., from a menu)?                    | `CreateDroneModelAction` (or similar)        |
| Step 2         | ...coordinating the use case flow?                           | `CreateDroneModelController`                 |
|                | ...validating input data (format, basic rules)?              | `CreateDroneModelController` / `DroneModelDTO` |
|                | ...creating the `DroneModel` domain object?                  | `DroneModelFactory` or `DroneModel` constructor (called by Controller/Service) |
|                | ...ensuring business rules (e.g., unique ID, valid profile)? | `DroneModel` (entity self-validation), `DroneModelService` (for cross-entity checks like uniqueness via repository) |
| Step 3         | ...persisting the `DroneModel`?                              | `DroneModelRepository` (e.g., `JpaDroneModelRepository`) |
| Step 4         | ...handling the bootstrap process for drone models?          | A dedicated `BootstrapService` or `DataLoader` component, which would use the `CreateDroneModelController` or `DroneModelService`. |

### 4.1. Realization

#### System Sequence Diagram (SSD)

**(Actor: Drone Tech)**
1.  Requests to create a new drone model.
2.  System prompts for drone model details (identifier, wind tolerance steps).
3.  Drone Tech provides the details.
4.  System validates data and creates the drone model.
5.  System confirms creation or reports errors.

![US240 - System Sequence Diagram](png/system-sequence-diagram/us-240-ssd.png)


#### Class Diagram

Key classes involved:
*   `CreateDroneModelUI`: (CLI/GUI) Handles user interaction.
*   `CreateDroneModelController`: (Application Layer) Receives data from UI, validates, interacts with domain services/repositories.
*   `DroneModelDTO`: (Data Transfer Object) Carries data between UI and Controller.
*   `DroneModelFactory`: (Domain Layer) Responsible for complex creation of `DroneModel` instances.
*   `DroneModel`: (Domain Entity) Represents the drone model, contains its properties and self-validation logic.
*   `WindToleranceStep`: (Domain Value Object) Represents a single step in the wind tolerance profile.
*   `DroneModelRepository`: (Infrastructure Layer Interface) Defines contract for `DroneModel` persistence.
*   `JpaDroneModelRepository`: (Infrastructure Layer Implementation) JPA-based implementation.
*   `BootstrapDroneModels`: (Application/Infrastructure) Component responsible for loading initial models during application startup.

![US240 - Class Diagram](png/class-diagram/us-240-class-diagram.png)


---

## 5. Implementation

1.  **UI Layer (`CreateDroneModelUI`):**
   *   Prompts the Drone Tech to enter the model identifier.
   *   Prompts for each step of the wind tolerance profile:
      *   Max wind speed for the current range.
      *   Corresponding positional tolerance.
      *   Indication if it's the "not safe to fly" threshold.
   *   Collects this data (likely into a DTO).
   *   Invokes the `CreateDroneModelController` with the DTO.
   *   Displays success or error messages.

2.  **Application Layer (`CreateDroneModelController`):**
   *   Receives the `DroneModelDTO`.
   *   Performs initial validation on the DTO.
   *   Checks for uniqueness of the model identifier via `DroneModelRepository` (or `DroneModelService`).
   *   If valid, invokes a `DroneModelFactory` or directly constructs the `DroneModel` entity with its `WindToleranceStep` objects.
   *   Calls `droneModelRepository.save(droneModel)`.
   *   Returns a success/failure result to the UI.

3.  **Domain Layer:**
   *   **`DroneModel` Entity:**
      *   Constructor validates that the identifier is not null/empty.
      *   Constructor/setter for `windToleranceProfile` validates the integrity of the steps (e.g., ordered, non-overlapping wind speeds, non-negative tolerances).
   *   **`WindToleranceStep` Value Object:**
      *   Immutable, holds `maxWindSpeed` and `positionalTolerance` (and potentially `isSafeToFly` flag).
      *   Constructor validates its own parameters (e.g., `maxWindSpeed > 0`, `positionalTolerance >= 0`).

4.  **Persistence Layer (`JpaDroneModelRepository`):**
   *   Implements `DroneModelRepository`.
   *   Method `findByIdentifier(String identifier)` to check for uniqueness.
   *   Method `save(DroneModel model)` to persist the model. The `windToleranceProfile` (list of VOs) would typically be persisted as an element collection or a related table depending on JPA mapping strategy.

5.  **Bootstrap Process:**
   *   A component (e.g., `DataLoader` executed at startup) will read predefined drone model configurations (e.g., from a properties file, JSON, or hardcoded).
   *   For each predefined model, it will use the `CreateDroneModelController` (or a dedicated service that bypasses UI-specific DTOs but uses the same core domain logic) to create and persist these models.

---

## 6. Integration/Demonstration

1.  Ensure the `CreateDroneModelAction` (or equivalent) is accessible to the Drone Tech role in the application menu/interface.
2.  Demonstrate creating a new drone model through the UI with valid data, including multiple wind tolerance steps.
3.  Verify the model is persisted correctly in the database by attempting to retrieve it or list all models (if US247 or similar exists).
4.  Demonstrate error handling:
   *   Attempting to create a model with an already existing identifier.
   *   Attempting to create a model with invalid wind tolerance data (e.g., inconsistent wind speed steps).
5.  Verify that on application startup, the bootstrap process creates any predefined drone models.
6.  (If other US are ready) Demonstrate using the newly created `DroneModel` when adding a drone to inventory (US241).

---

## 7. Observations

*   The uniqueness check for the model identifier is crucial. Define whether it's case-sensitive.
*   The representation of the "not safe to fly" condition within the `WindToleranceStep` needs to be consistent (e.g., a very high tolerance value, a boolean flag, or a specific sentinel value for `positionalTolerance`).
*   The `windToleranceProfile` is an ordered list. The order of steps matters as it defines contiguous ranges.
*   The bootstrap process is an important aspect for initial setup and testing.
*   Consider using a `DroneModelFactory` if the creation of `DroneModel` with its `windToleranceProfile` becomes complex.

---
