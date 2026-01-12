# US 310 - Create Show Proposal

## 1. Context

This user story enables a CRM Collaborator to start the process of creating a show proposal to respond to customer requests. The proposal includes the total number of drones to be used in the show, and all figures in the show must use all drones. The proposal follows a default template that is automatically created if it doesn't exist.

### 1.1 List of issues

**Analysis:**
- Determine how a CRM Collaborator can initiate a show proposal creation
- Ensure the system enforces the requirement that all figures use all drones
- Ensure the proposal follows the default template
- Define the initial state of a show proposal (DRAFT status)
- Handle the relationship with the originating ShowRequest

**Design:**
- Define the interaction between the UI, controller, and repository
- Ensure the domain model supports creating and persisting show proposals
- Design the default template structure
- Implement proper status management

**Implementation:**
- Implement the `CreateShowProposalUI`, `CreateShowProposalController`, and repository methods
- Ensure the `ShowProposal` domain class supports creation and validation
- Implement the default template system for proposals
- Implement status management workflow

**Test:**
- Unit tests for `ShowProposal` and related classes
- Integration tests for proposal creation workflow

---

## 2. Requirements

**US310** - As a CRM Collaborator, I want to start the process for creating a show proposal so that we can reply to the customer.

**Acceptance Criteria:**
- The system must allow a CRM Collaborator to create a new show proposal
- The proposal must include the total number of drones to be used
- All figures in the show must use all drones
- The proposal must follow a default template (created automatically if not exists)
- The proposal must be created in DRAFT status
- The proposal must be linked to an originating ShowRequest
- The user must be informed if required fields are missing or invalid

**Dependencies/References:**
- ShowRequest management system
- Template management system
- CRM Collaborator role management

**Client clarifications:**
No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`ShowProposal`**: Represents a show proposal with:
  - Unique identifier (id)
  - Reference to originating ShowRequest
  - Total number of drones
  - List of configured figures (ShowProposalFigure)
  - List of proposed drone models (ProposedDroneConfiguration)
  - Template reference
  - Status (DRAFT, FIGURES_CONFIGURED, VIDEO_ADDED, SENT_TO_CUSTOMER, ACCEPTED_BY_CUSTOMER, REJECTED_BY_CUSTOMER, SCHEDULED, COMPLETED)
  - Customer acceptance email reference
  - Feedback and CRM response fields
  - Creation and update timestamps

![Domain model](png/domain-model/us310_Domain_Model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the CRM Collaborator?                                     | `CreateShowProposalUI`                           |
|                | ...activating the UI from the menu?                                           | `CreateShowProposalAction`                       |
| Step 2         | ...coordinating the overall use case?                                         | `CreateShowProposalController`                   |
|                | ...validating inputs and template compliance?                                 | `CreateShowProposalController` / `ShowProposal` (Domain) |
| Step 3         | ...persisting the new show proposal?                                          | `ShowProposalRepository` (via Controller)        |
| Step 4         | ...representing the proposal for display?                                     | `ShowProposalDTO`, `ShowProposalPrinter`         |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US310 - System Sequence Diagram](png/system-sequence-diagram/us310-ssd.png)

#### Class Diagram

![US310 - Class Diagram](png/class-diagram/us310-class-diagram.png)

### 4.2. Acceptance Tests

From `ShowProposalTest.java`:

**Verifies successful creation of show proposal**
```java
@Test
void testCreateShowProposal_Success() {
    ShowProposal proposal = new ShowProposal(showRequest, 10);
    assertEquals(showRequest, proposal.getOriginatingShowRequest());
    assertEquals(10, proposal.getTotalNumberOfDrones());
    assertEquals(ProposalStatus.DRAFT, proposal.getStatus());
    assertNotNull(proposal.getCreatedAt());
    assertNotNull(proposal.getUpdatedAt());
}
```

**Verifies exception is thrown for null show request**
```java
@Test
void testCreateShowProposal_NullShowRequest() {
    assertThrows(IllegalArgumentException.class, () -> new ShowProposal(null, 5));
}
```

**Verifies successful addition of proposed drone model**
```java
@Test
void testAddProposedDroneModel_Success() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    DroneModel droneModel = Mockito.mock(DroneModel.class);
    proposal.addProposedDroneModel(droneModel, 3);
    assertEquals(1, proposal.getProposedDroneModels().size());
    assertEquals(3, proposal.getProposedDroneModels().get(0).getQuantity());
}
```

**Verifies exception is thrown for invalid quantity**
```java
@Test
void testAddProposedDroneModel_InvalidQuantity() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    DroneModel droneModel = Mockito.mock(DroneModel.class);
    assertThrows(IllegalArgumentException.class, () -> proposal.addProposedDroneModel(droneModel, 0));
}
```

From `CreateShowProposalControllerTest.java`:

**Verifies successful creation of show proposal**
```java
@Test
void ensureShowProposalIsCreatedSuccessfully() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showRequests()).thenReturn(showRequestRepo);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        
        controller = new CreateShowProposalController();
        
        ShowRequest mockRequest = mock(ShowRequest.class);
        when(showRequestRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockRequest));
        
        ShowProposal mockProposal = mock(ShowProposal.class);
        when(proposalRepo.save(any(ShowProposal.class))).thenReturn(mockProposal);
        
        ShowProposal result = controller.createShowProposal(1L, 10);
        
        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(proposalRepo).save(any(ShowProposal.class));
    }
}
```
**Verifies exception is thrown when show request is not found**

```java
@Test
void ensureExceptionIsThrownWhenShowRequestNotFound() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showRequests()).thenReturn(showRequestRepo);
        when(showRequestRepo.ofIdentity(anyLong())).thenReturn(Optional.empty());
        
        controller = new CreateShowProposalController();
        
        assertThrows(IllegalArgumentException.class, () -> {
            controller.createShowProposal(99L, 10);
        });
    }
}
```

---
## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.proposals` package):**
   - `CreateShowProposalUI`: Handles user interaction for:
     - Reading the total number of drones
     - Displaying success/error messages
   - `CreateShowProposalAction`: Integrates the UI into the main menu

2. **Application Layer (`com.shodrone.proposals.application` package):**
   - `CreateShowProposalController`:
     - `createShowProposal(ShowProposalDTO dto)`:
       - Validates user authorization (must be CRM_COLLABORATOR)
       - Validates input data
       - Creates or retrieves default template
       - Creates new `ShowProposal` instance
       - Sets initial DRAFT status
       - Saves to repository
       - Returns the created proposal

3. **Domain Layer:**
   - `com.shodrone.showProposalManagement.domain.ShowProposal`: Entity representing a show proposal with:
     - `id`: Unique identifier (auto-generated)
     - `originatingShowRequest`: Reference to the original request
     - `totalNumberOfDrones`: Number of drones in the show
     - `configuredFigures`: List of figures in the show
     - `proposedDroneModels`: List of drone configurations
     - `template`: Template reference (default if none specified)
     - `status`: Current status (DRAFT, FIGURES_CONFIGURED, VIDEO_ADDED, SENT_TO_CUSTOMER, ACCEPTED_BY_CUSTOMER, REJECTED_BY_CUSTOMER, SCHEDULED, COMPLETED)
     - `simulationVideoLink`: Link to simulation video
     - `customerAcceptanceEmailReference`: Reference to customer acceptance
     - `feedback`: Customer feedback
     - `crmResponse`: CRM response to feedback
     - `createdAt` and `updatedAt`: Timestamps
   - `com.shodrone.showProposalManagement.dto.ShowProposalDTO`: Data transfer object
   - `com.shodrone.presentation.proposals.ShowProposalPrinter`: Formats proposal information

4. **Persistence Layer:**
   - `ShowProposalRepository`: Used by `CreateShowProposalController` to:
     - Save new proposals
     - Find proposals by ID
     - List proposals by status
   - `ProposalTemplateRepository`: Used to manage proposal templates

---

## 6. Integration/Demonstration

1. Ensure the `CreateShowProposalAction` is correctly registered in `MainMenu.java`:
   ```java
   // In MainMenu.java
   private Menu buildProposalsMenu() {
       final Menu menu = new Menu("📝 Proposals");
       menu.addItem(PROPOSAL_CREATION_OPTION, "➕ Create new show proposal", new CreateShowProposalAction());
       return menu;
   }
   ```

## 7. Observations

- The domain model focuses on the core entities and their relationships, without exposing implementation details.
- The `ShowProposal` is the root entity that aggregates all related entities.
- The `ProposalStatus` enum represents the different states a proposal can be in.
- The relationship between `ShowProposal` and `ShowRequest` is one-to-one, as each proposal is created from a single request.
- The relationship between `ShowProposal` and `ProposalTemplate` is one-to-one, as each proposal uses a single template.
- The domain model follows the principles of Domain-Driven Design, with clear boundaries and relationships.
- The model is designed to support the business rules and constraints of the proposal creation process.