# US243 - List drones in the inventory

## 1. Context

This User Story outlines the procedure for a Drone Tech to view a list of drones currently registered within the system's inventory. The core requirement of this user story is to enable the listing of *active* drones that belong to a *specific, given model*. The existing system components offer a more general listing capability, allowing for filtering by status, by model name individually, or listing all drones without filters.

### 1.1 List of Issues (Mapping to GitHub Issue Structure)

**Analysis & Design:**
*   **Analysis:**
    *   Clarify how a Drone Tech will specify the criteria for listing, specifically focusing on obtaining the "active" status and the desired model name. The current implementation provides separate filtering options rather than a combined one.
    *   Define "active" status precisely within the context of the `DroneStatus` enumeration. It is anticipated that this corresponds to the `ACTIVATED` status.
    *   Determine the method for the user to provide the model name for filtering.
    *   Specify the set of information to be displayed for each drone in the resulting list (e.g., serial number, model name, current status).
    *   Ensure that the listing functionality respects user authorization, restricting access to users with the Drone Tech role or equivalent permissions.
    *   Consider potential performance implications, especially when dealing with a large inventory of drones, although this is often an optimization addressed later in development.
*   **Design:**
    *   Define the interaction flow: The UI will prompt for the necessary criteria (model name, with an implicit understanding of "active" status). The Controller will then call the appropriate service with these parameters. The Service will use the repository to fetch the drones that match these combined filters, and the results will be returned and displayed by the UI. The current UI and Controller design offers multiple distinct filtering paths.
    *   Design the required methods within the Application Service (`ListDroneService`) and the Repository (`DroneRepository`) to effectively support the combined filtering (model name AND active status). The current system has `findByModelName` and `findByStatus` methods, but lacks a direct method for combined filtering.
    *   Design the data transfer mechanism between layers, utilizing `DroneDTO` for this purpose.
    *   Ensure that authorization checks are consistently performed at the service level.

**Implementation:**
*   Develop or update the UI (`ListDronesUI`) to gather the listing criteria from the Drone Tech. This involves obtaining the model name and implicitly applying the filter for `ACTIVATED` status to align with the core user story requirement. The current UI supports multiple, separate listing options.
*   Develop or update the Application Controller (`ListDronesController`) to receive the criteria from the UI, orchestrate the call to the service, and handle the conversion of domain entities to DTOs for presentation. The current Controller exposes methods for each distinct filtering option available in the UI.
*   Develop or update the Application Service (`ListDroneService`) to house the core listing logic, perform necessary authorization, and interact with the `DroneRepository`. This service will need to implement the specific filtering logic. The current Service provides separate methods for each filter type.
*   Ensure the `DroneRepository` is equipped with appropriate methods to fetch drones based on the combined criteria. While `findByModelName` and `findByStatus` methods exist, a method such as `findByModelNameAndStatus` would be necessary to meet the strict requirement of the user story.
*   Confirm that the `Drone` entity includes a `toDTO()` method for data transfer.

**Testing:**
*   Formulate test cases, including:
    *   Successfully listing active drones of a specific model when such drones are present in the inventory.
    *   Attempting to list active drones of a specific model when no such drones exist.
    *   Attempting to list active drones of a specific model when the model itself is not registered in the system.
    *   (Reflecting current system capabilities) Listing drones based on a specific status.
    *   (Reflecting current system capabilities) Listing drones based on a specific model name, irrespective of their status.
    *   (Reflecting current system capabilities) Listing all drones in the inventory.
    *   Verifying that the information displayed for each drone in the list is accurate and complete.
    *   Confirming that authorization mechanisms correctly prevent unauthorized users from accessing the drone listing feature.

---

## 2. Requirements

**US243** - As a Drone Tech, I want to list active drones of a given model in the inventory.

**Acceptance Criteria:**
1.  A Drone Tech must be able to provide the name of a `DroneModel` as a filter criterion.
2.  The system must display a list of all drones from the inventory that are associated with the specified model AND currently have an `ACTIVATED` status.
3.  If no drones meet both criteria (i.e., no drones of that model exist, or none of the drones of that model are `ACTIVATED`), the system must clearly indicate that no matching drones were found.
4.  If the `DroneModel` name provided by the user does not correspond to any existing model in the system, this scenario should be handled gracefully (e.g., by reporting that no drones were found for that model).
5.  For each drone included in the displayed list, its serial number, model name, and current status must be shown.
6.  Access to this listing functionality must be restricted to users possessing appropriate roles, such as Drone Tech.

**Dependencies/References:**
*   **US240 Create Drone Model:** `DroneModel` entities must be present in the system.
*   **US241 Add drone to the inventory:** `Drone` entities, associated with specific models and having a status, must exist in the inventory.
*   **US242 Remove drone from the inventory:** The concept of a drone's status, particularly `ACTIVATED`, is relevant to this user story.
*   **User Story Description:** "As a Drone Tech, I want to list active drones of a given model in the inventory."

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain objects relevant to this user story are:

*   **`Drone` Entity:** This entity encapsulates information about an individual drone, including its `serialNumber`, a reference to its `DroneModel`, and its current `status`.
*   **`DroneModel` Entity:** This entity represents a specific type or model of a drone. It is referenced by `Drone` instances and is identified by its `modelName`.
*   **`DroneStatus` Enum:** This enumeration defines the possible operational states of a drone, such as `ACTIVATED` or `DEACTIVATED`. The term "active" in the context of this user story directly maps to the `ACTIVATED` value within this enum.
*   **`SerialNumber` Value Object:** This value object represents the unique identifier assigned to a `Drone`.

---

## 4. Design

| Interaction ID | Question: What class/component is responsible for?                                             | Answer                                                                     |
|----------------|------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech to initiate the listing process?                            | `ListDronesUI`                                                             |
|                | ...activating the user interface for this functionality?                                       | `ListDronesAction`                                                         |
| Step 2         | ...prompting the user for and collecting the necessary filtering criteria (i.e., model name)?  | `ListDronesUI`                                                             |
| Step 3         | ...coordinating the overall flow of the drone listing use case?                                | `ListDronesController`                                                     |
|                | ...ensuring the user is authorized to perform this action?                                     | `ListDroneService` (which is invoked by the Controller and uses `AuthorizationService`) |
|                | ...fetching drones from the repository based on the combined filtering criteria (`ACTIVATED` status AND the given model name)? | `ListDroneService` (utilizing the `DroneRepository`)                       |
| Step 4         | ...transforming domain entities (`Drone`) into presentation-friendly objects (`DroneDTO`)?     | `ListDronesController` (after receiving the results from the Service)      |
| Step 5         | ...displaying the compiled list of drones or a "no drones found" message to the user?          | `ListDronesUI`                                                             |

### 4.1. Realization

#### System Sequence Diagram (SSD)

**(Actor: Drone Tech)**
1.  The Drone Tech initiates a request to list drones.
2.  The System responds by prompting the Drone Tech to enter a model name to be used as a filter.
3.  The Drone Tech provides the desired model name.
4.  The System then queries its data store to fetch all drones that match the specified model name AND are currently in an 'ACTIVATED' status.
5.  Finally, the System presents either the list of matching drones (displaying their serial number, model, and status) or a message indicating that no drones meeting the criteria were found.

*This SSD reflects the specific requirement of the user story. The current system's UI offers multiple listing options, which would result in a more branched SSD.*

![US243 - System Sequence Diagram](png/system-sequence-diagram/us-243-ssd.png)
*(Placeholder for SSD image)*


#### Class Diagram

Key classes involved in this user story:
*   `ListDronesUI`: A Command Line Interface (CLI) component responsible for gathering user input and displaying the output.
*   `ListDronesAction`: An Action class that initiates the `ListDronesUI`.
*   `ListDronesController`: An Application Layer component that orchestrates the listing process and handles the conversion of data to DTOs.
*   `ListDroneService`: An Application Service that encapsulates the core listing logic, including authorization and interaction with the repository. The current service provides methods for listing all drones, by model, and by status individually.
*   `DroneDTO`: A Data Transfer Object used to carry drone information from the controller to the UI for display.
*   `Drone`: The Domain Entity representing the drone, which is the subject of the listing.
*   `DroneRepository`: An Infrastructure Layer Interface that provides methods for fetching drone data from the persistence store. For the strict user story requirement, this would need a method supporting combined filtering.
*   `AuthorizationService`: A service utilized by `ListDroneService` for managing access control.
*   `ShodroneRoles`: An enumeration used for role-based authorization.

![US243 - Class Diagram](png/class-diagram/us-243-class-diagram.png)
*(Placeholder for Class Diagram image)*

---

## 5. Implementation

1.  **UI Layer (`ListDronesUI`):**
    *   The UI presents menu options allowing the user to choose different types of drone listings (e.g., by Status, by Model name, or List All). This implementation offers more flexibility than the strict user story requirement but aligns with the current system's capabilities.
    *   It reads the user's choice from the console.
    *   Depending on the choice, it prompts the user for any necessary additional input (such as a status string or a model name string).
    *   It then invokes the corresponding method on the `ListDronesController`.
    *   The UI iterates over the `List<DroneDTO>` returned by the controller and prints the details for each drone.
    *   It includes error handling for invalid input, such as an `IllegalArgumentException` if an invalid status is entered.

2.  **Application Layer (`ListDronesController`):**
    *   This controller initializes an instance of `ListDroneService`.
    *   It exposes public methods such as `allDrones()`, `findDronesByStatus(DroneStatus)`, and `findDronesByModelName(String)`. To strictly fulfill the user story, a method like `findActiveDronesByModel(String modelName)` would be the primary focus.
    *   The controller delegates the actual data fetching logic to the `ListDroneService`.
    *   It is responsible for converting the `Iterable<Drone>` (domain entities) returned by the service into a `List<DroneDTO>` (data transfer objects) by calling the `Drone.toDTO()` method on each entity.

3.  **Application Service (`ListDroneService`):**
    *   This service is initialized with an `AuthorizationService` and a `DroneRepository`.
    *   It provides methods like `listAllDrones()`, `listDronesByModel(String modelName)`, and `listDronesByStatus(DroneStatus status)`.
    *   **Authorization:** Each public listing method within this service explicitly performs an authorization check (e.g., `authz.ensureAuthenticatedUserHasAnyOf(...)`) to ensure that the authenticated user possesses one of the required roles (`DRONE_TECH`, `POWER_USER`, `ADMIN`). This effectively addresses the access control aspect of the user story.
    *   **Filtering:** The service uses the injected `DroneRepository` to perform data retrieval based on the parameters passed to its methods. Currently, there isn't a dedicated method that performs the *combined* filter (active status AND specific model) as required by the precise wording of the user story.

4.  **Domain Layer:**
    *   **`Drone` Entity:** This entity provides the `toDTO()` method, which facilitates the transfer of its data to the presentation layer in a structured DTO format. It also contains the `status` attribute, which is crucial for filtering.
    *   **`DroneStatus` Enum:** This enumeration is used by both the service and the repository for filtering drones based on their status.
    *   **`DroneModel` Entity:** This entity is referenced by `Drone` instances, and its name (`modelName`) is used as a filtering criterion.
    *   **`SerialNumber` Value Object:** This is part of the `Drone` entity and its value is displayed in the output list.

5.  **Persistence Layer (`DroneRepository`):**
    *   The repository provides methods such as `findAll()`, `findByModelName(String)`, and `findByStatus(DroneStatus)`. These methods support the various listing options currently implemented in the system. To fully support the strict requirement of the user story (listing "active drones of a given model"), a new method like `List<Drone> findByModelNameAndStatus(String modelName, DroneStatus status)` would need to be added to this interface and its corresponding implementation.

---

## 6. Integration/Demonstration

1.  Ensure that the `ListDronesAction` (or equivalent menu entry) is accessible to users who hold the Drone Tech, Power User, or Admin roles.
2.  **Scenario 1 (Current System Capability): List All Drones**
    *   The user executes the "List Drones" action.
    *   They choose option '3' ("List all drones") from the menu.
    *   Verify that all drones currently present in the inventory are displayed, showing their serial number, model, and status.
3.  **Scenario 2 (Current System Capability): List Drones by Status**
    *   The user executes the "List Drones" action.
    *   They choose option '1' ("Status").
    *   They enter a valid status (e.g., "ACTIVATED").
    *   Verify that the list displays only those drones that have the specified status.
    *   Test with an invalid status string to ensure proper error handling.
4.  **Scenario 3 (Current System Capability): List Drones by Model Name**
    *   The user executes the "List Drones" action.
    *   They choose option '2' ("Model name").
    *   They enter the name of an existing `DroneModel`.
    *   Verify that all drones belonging to that model (regardless of their current status) are displayed.
    *   Test with a non-existent model name to confirm that a "No drones found" message is displayed.
5.  **Scenario 4 (Strict User Story Requirement - Requires System Modification): List Active Drones of a Specific Model**
    *   *(This scenario cannot be fully demonstrated with the current system components as they stand, as it requires a combined filter not yet explicitly implemented).*
    *   If the system were modified to support this: The user would execute the action (or a specific sub-option if added for this purpose).
    *   They would enter the desired model name.
    *   Verify that the list displays *only* drones of that model which also have the `ACTIVATED` status.
    *   Test with a model name that exists but has no drones in the `ACTIVATED` state.
    *   Test with a model name that does not exist in the system.
6.  **Authorization Check:**
    *   Attempt to perform the listing operation using a user account that does *not* have any of the required roles (e.g., a standard user with no special permissions). Verify that access is denied, for instance, by the system throwing an authorization exception.

---

## 7. Observations

*   The current system implementation offers a more versatile listing functionality than what is strictly mandated by the user story text. While US243 specifically requests "active drones of a given model," the existing components allow for listing by status, by model name, or listing all drones. This broader functionality is operational but doesn't precisely align with the singular, combined filtering requirement as stated.
*   To adhere strictly to the US243 requirement, the UI would ideally only prompt for the model name. The controller, service, and repository layers would then internally apply the `status=ACTIVATED` filter in conjunction with the model name filter. This would necessitate a new data retrieval method, such as `findByModelNameAndStatus(String modelName, DroneStatus status)`, within the `DroneRepository` and `ListDroneService`.
*   The architectural separation into `ListDronesController` and `ListDroneService` is a sound design choice, promoting clear responsibilities, with the service layer handling business logic and authorization concerns.
*   The utilization of `DroneDTO` for transferring data to the UI effectively maintains a separation of concerns between the domain logic and the presentation layer.
*   Authorization checks are correctly implemented within the `ListDroneService`, ensuring that access to the listing feature is restricted to users with the appropriate, authorized roles.

---