# US 311 - Add Drones to a Proposal

## 1. Context

This user story enables a CRM Collaborator to configure the list of drone models (number of drones and model) for a show proposal. The drones in the proposal must be compatible with the drones in Shodrone's inventory, and the number of drones of a given type in a proposal cannot exceed the total number of active drones of that type in the inventory. The configured drones must be used by all figures in the show.

### 1.1 List of issues

**Analysis:**
- Determine how a CRM Collaborator can add drones to a proposal
- Ensure compatibility with Shodrone's inventory
- Validate that drone quantities don't exceed available inventory
- Handle the relationship between proposals and drone models
- Update total number of drones when configurations change
- Ensure all figures use all configured drones

**Design:**
- Define the interaction between the UI, controller, and repository
- Design the inventory validation mechanism
- Ensure the domain model supports adding drones to proposals
- Implement proper quantity validation
- Implement figure-drone relationship validation

**Implementation:**
- Implement the `AddDronesToProposalUI`, `AddDronesToProposalController`, and repository methods
- Ensure the `ShowProposal` and `ProposedDroneConfiguration` domain classes support the relationship
- Implement inventory validation logic in `DroneModel`
- Implement total drone count update mechanism
- Implement figure-drone relationship validation

**Test:**
- Unit tests for drone addition validation
- Integration tests for inventory compatibility
- Tests for total drone count updates
- Tests for figure-drone relationship validation

---

## 2. Requirements

**US311** - As a CRM Collaborator, I want to configure the list of drone models (number of drones and model) of a show proposal.

**Acceptance Criteria:**
- The system must allow a CRM Collaborator to add drone models to a proposal
- Each drone model addition must specify the quantity
- The drones must be compatible with Shodrone's inventory
- The number of drones of a given type cannot exceed the total number of active drones of that type in the inventory
- The system must validate inventory availability
- The system must update the total number of drones in the proposal
- The user must be informed if the requested drone quantity exceeds available inventory

**Dependencies/References:**
- US310 (Create Show Proposal)
- Drone inventory management system
- Drone model management system

**Client clarifications:**
No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`ShowProposal`**: Represents a show proposal with:
  - List of proposed drone models (ProposedDroneConfiguration)
  - Total number of drones
  - Status and other proposal details
- **`ProposedDroneConfiguration`**: Represents the configuration of drones in a proposal:
  - Reference to drone model
  - Quantity of drones
  - Reference to the proposal
- **`DroneModel`**: Represents a drone model with:
  - Model details
  - Available quantity in inventory
  - Active status

![Domain model](png/domain-model/us311_domain_model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the CRM Collaborator?                                     | `AddDronesToProposalUI`                          |
|                | ...activating the UI from the menu?                                           | `AddDronesToProposalAction`                      |
| Step 2         | ...coordinating the overall use case?                                         | `AddDronesToProposalController`                  |
|                | ...validating inventory availability?                                         | `DroneModel` (hasAvailableDrones)                |
| Step 3         | ...persisting the drone configuration?                                        | `ShowProposalRepository` (via Controller)        |
| Step 4         | ...updating total drone count?                                                | `ShowProposal` (updateTotalNumberOfDrones)       |
| Step 5         | ...validating figure-drone relationship?                                      | `ShowProposalFigure` (validateDroneUsage)        |
| Step 6         | ...representing the drone configuration for display?                          | `ProposedDroneConfigurationDTO`, `DroneConfigPrinter` |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US311 - System Sequence Diagram](png/system-sequence-diagram/us311-ssd.png)

#### Class Diagram

![US311 - Class Diagram](png/class-diagram/us311-class-diagram.png)

### 4.2. Acceptance Tests

From `ProposedDroneConfigurationTest.java`:

**Verifies successful creation of drone configuration**
```java
@Test
void testConstructorAndGetters() {
    ShowProposal proposal = Mockito.mock(ShowProposal.class);
    DroneModel droneModel = Mockito.mock(DroneModel.class);

    ProposedDroneConfiguration config = new ProposedDroneConfiguration(proposal, droneModel, 5);

    assertEquals(proposal, config.getDroneModel() == null ? null : proposal);
    assertEquals(droneModel, config.getDroneModel());
    assertEquals(5, config.getQuantity());
}
```

**Verifies equality comparison with same ID**
```java
@Test
void testEquals_SameId() throws Exception {
    ShowProposal proposal1 = Mockito.mock(ShowProposal.class);
    DroneModel droneModel1 = Mockito.mock(DroneModel.class);
    ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);
    ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);

    setId(c1, 10L);
    setId(c2, 10L);

    assertEquals(c1, c2);
    assertEquals(c1.hashCode(), c2.hashCode());
}
```

**Verifies equality comparison with different IDs**
```java
@Test
void testEquals_DifferentId() throws Exception {
    ShowProposal proposal1 = Mockito.mock(ShowProposal.class);
    DroneModel droneModel1 = Mockito.mock(DroneModel.class);
    ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);
    ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal1, droneModel1, 3);

    setId(c1, 1L);
    setId(c2, 2L);

    assertNotEquals(c1, c2);
}
```

**Verifies equality comparison with same fields but no ID**
```java
@Test
void testEquals_SameFields_NoId() {
    ShowProposal proposal = Mockito.mock(ShowProposal.class);
    DroneModel droneModel = Mockito.mock(DroneModel.class);

    ProposedDroneConfiguration c1 = new ProposedDroneConfiguration(proposal, droneModel, 2);
    ProposedDroneConfiguration c2 = new ProposedDroneConfiguration(proposal, droneModel, 2);

    assertEquals(c1, c2);
    assertEquals(c1.hashCode(), c2.hashCode());
}
```

From `AddDronesToProposalControllerTest.java`:

**Verifies successful addition of drones to proposal**
```java
@Test
void ensureDronesAreAddedToProposalSuccessfully() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);
        
        controller = new AddDronesToProposalController();
        
        ShowProposal mockProposal = mock(ShowProposal.class);
        when(mockProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockProposal));
        
        DroneModel mockModel = mock(DroneModel.class);
        when(droneModelRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockModel));
        
        Map<Long, Integer> droneConfigs = Collections.singletonMap(1L, 5);
        
        ShowProposal result = controller.addDronesToProposal(1L, droneConfigs);
        
        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(mockProposal).addProposedDroneModel(any(DroneModel.class), eq(5));
        verify(proposalRepo).save(mockProposal);
    }
}
```

**Verifies exception is thrown when proposal is not in DRAFT status**
```java
@Test
void ensureExceptionIsThrownWhenProposalNotInDraft() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        
        controller = new AddDronesToProposalController();
        
        ShowProposal mockProposal = mock(ShowProposal.class);
        when(mockProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockProposal));
        
        Map<Long, Integer> droneConfigs = Collections.singletonMap(1L, 5);
        
        assertThrows(IllegalStateException.class, () -> {
            controller.addDronesToProposal(1L, droneConfigs);
        });
    }
}
```

---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.proposals` package):**
   - `AddDronesToProposalUI`: Handles user interaction for:
     - Selecting a drone model
     - Specifying the quantity
     - Displaying available inventory
     - Showing success/error messages
   - `AddDronesToProposalAction`: Integrates the UI into the main menu

2. **Application Layer (`com.shodrone.proposals.application` package):**
   - `AddDronesToProposalController`:
     - `addDronesToProposal(Long proposalId, String modelId, int quantity)`:
       - Validates user authorization (must be CRM_COLLABORATOR)
       - Checks inventory availability using `DroneModel.hasAvailableDrones()`
       - Creates new `ProposedDroneConfiguration`
       - Updates the proposal's total drone count
       - Validates figure-drone relationships
       - Returns the updated proposal

3. **Domain Layer:**
   - `com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration`: Entity representing drone configuration in a proposal
   - `com.shodrone.dronemanagement.domain.DroneModel`: Entity representing a drone model with:
     - `hasAvailableDrones(quantity: int)`: Validates inventory availability
     - `getAvailableQuantity()`: Returns current available drones
   - `com.shodrone.showProposalManagement.domain.ShowProposalFigure`: Entity representing a figure in the show with:
     - `validateDroneUsage()`: Ensures all configured drones are used
   - `com.shodrone.showProposalManagement.dto.ProposedDroneConfigurationDTO`: Data transfer object
   - `com.shodrone.presentation.proposals.DroneConfigPrinter`: Formats configuration information

4. **Persistence Layer:**
   - `ShowProposalRepository`: Used by `AddDronesToProposalController` to:
     - Update proposals with new drone configurations
     - Find proposals by ID
   - `DroneModelRepository`: Used to:
     - Find drone models by ID
     - Check inventory availability

---

## 6. Integration/Demonstration

1. Ensure the `AddDronesToProposalAction` is correctly registered in `MainMenu.java`:
   ```java
   // In MainMenu.java
   private Menu buildProposalsMenu() {
       final Menu menu = new Menu("📝 Proposals");
       // ... other items
       menu.addItem(ADD_DRONES_OPTION, "➕ Add drones to proposal", new AddDronesToProposalAction());
       return menu;
   }
   ``` 

## 7. Observations

- The domain model focuses on the core entities and their relationships, without exposing implementation details.
- The `ShowProposal` is the root entity that aggregates all related entities.
- The `ProposedDroneConfiguration` represents the configuration of drones for a proposal.
- The relationship between `ShowProposal` and `ProposedDroneConfiguration` is one-to-many, as a proposal can have multiple drone configurations.
- The relationship between `ProposedDroneConfiguration` and `DroneModel` is many-to-one, as multiple configurations can reference the same model.
- The `DroneStatus` enum represents the different states a drone can be in.
- The domain model follows the principles of Domain-Driven Design, with clear boundaries and relationships.
- The model is designed to support the business rules and constraints of drone configuration and inventory management. 