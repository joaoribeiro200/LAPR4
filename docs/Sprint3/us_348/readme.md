# US 348 - Generate Show Description

## 1. Context

This user story enables a Drone Tech to generate a detailed show description document for scheduled proposals. The description includes customer information, show details, drone configurations, and figure descriptions. The document is formatted as a formal proposal letter with an annex containing technical details.

### 1.1 List of issues

**Analysis:**
- Determine the required information for the show description
- Define the document structure and format
- Handle customer and proposal data retrieval
- Generate formatted description text
- Save description to file
- Ensure proper authorization

**Design:**
- Define the interaction between UI, controller, and service
- Design the description generation mechanism
- Implement file saving functionality
- Ensure proper authorization checks

**Implementation:**
- Implement the `GenerateShowDescriptionUI`, `GenerateShowDescriptionController`, and `GenerateShowDescriptionService`
- Implement the description generation logic
- Implement file saving functionality
- Implement authorization checks

**Test:**
- Unit tests for description generation
- Integration tests for file saving
- Tests for authorization checks

---

## 2. Requirements

**US348** - As a Drone Tech, I want to generate a show description document for scheduled proposals, so that I can provide detailed information about the show to the customer.

**Acceptance Criteria:**
- The system must allow a Drone Tech to generate a show description for scheduled proposals
- The description must include:
  - Customer information (name, address, VAT number)
  - Show reference and date
  - Introduction text
  - Simulation video link (if available)
  - Insurance information
  - Show details (location, date, time, duration)
  - List of drones used
  - List of figures
- The description must be saved to a file
- The user must be informed if the proposal is not found
- The system must validate user access rights (DRONE_TECH or POWER_USER)

**Dependencies/References:**
- US310 (Create Show Proposal)
- US311 (Configure Drone Models)
- US315 (Add Video to Proposal)

**Client clarifications:**
No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`ShowProposal`**: Represents a show proposal with:
  - ID
  - Simulation video link
  - Proposed drone models
  - Configured figures
  - Originating show request
- **`ShowRequest`**: Contains show details:
  - Location
  - Date
  - Time
  - Duration
  - Customer VAT number
- **`Customer`**: Contains customer information:
  - Name
  - Address
  - VAT number
- **`ShowProposalFigure`**: Represents a figure in the proposal
- **`ProposedDroneConfiguration`**: Represents drone configuration

![Domain model](png/domain-model/us348-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the Drone Tech?                                           | `GenerateShowDescriptionUI`                       |
|                | ...activating the UI from the menu?                                           | `GenerateShowDescriptionAction`                   |
| Step 2         | ...coordinating the overall use case?                                         | `GenerateShowDescriptionController`               |
|                | ...generating the description?                                                | `GenerateShowDescriptionService`                  |
| Step 3         | ...saving the description to file?                                            | `GenerateShowDescriptionService`                  |
| Step 4         | ...displaying the result?                                                     | `GenerateShowDescriptionUI`                       |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US348 - System Sequence Diagram](png/system-sequence-diagram/us348-ssd.png)

#### Class Diagram

![US348 - Class Diagram](png/class-diagram/us348-class-diagram.png)

### 4.2. Acceptance Tests

From `GenerateShowDescriptionControllerTest.java`:

**Verifies successful listing of accepted proposals**
```java
@Test
void listAcceptedProposals_Success() {
    // Arrange
    ShowProposal proposal1 = mock(ShowProposal.class);
    ShowProposal proposal2 = mock(ShowProposal.class);
    when(proposalRepo.findByStatus(ProposalStatus.SCHEDULED))
            .thenReturn(Arrays.asList(proposal1, proposal2));

    // Act
    List<ShowProposal> result = controller.listAcceptedProposals();

    // Assert
    assertEquals(2, result.size());
    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
}
```

**Verifies successful saving of show description**
```java
@Test
void saveShowDescription_Success() throws IOException {
    // Arrange
    Long proposalId = 1L;
    String outputPath = "test/path/description.txt";

    // Act
    controller.saveShowDescription(proposalId, outputPath);

    // Assert
    verify(service).saveShowDescription(proposalId, outputPath);
}
```

**Verifies exception is thrown when saving fails**
```java
@Test
void saveShowDescription_IOException() throws IOException {
    // Arrange
    Long proposalId = 1L;
    String outputPath = "test/path/description.txt";
    doThrow(new IOException("Test error")).when(service).saveShowDescription(proposalId, outputPath);

    // Act & Assert
    assertThrows(IOException.class, () -> controller.saveShowDescription(proposalId, outputPath));
}
```

**Verifies authorization check**
```java
@Test
void ensureAuthenticatedUserHasAnyOf_Success() {
    // Arrange
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any(), any());
    // Act
    controller.listAcceptedProposals();

    // Assert
    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
}
```

---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.proposals` package):**
   - `GenerateShowDescriptionUI`: Handles user interaction for:
     - Listing scheduled proposals
     - Selecting a proposal
     - Specifying output file path
     - Displaying success/error messages
   - `GenerateShowDescriptionAction`: Integrates the UI into the main menu

2. **Application Layer (`com.shodrone.proposals.application` package):**
   - `GenerateShowDescriptionController`:
     - `listAcceptedProposals()`: Lists proposals with status SCHEDULED
     - `generateShowDescription(Long proposalId)`: Generates description text
     - `saveShowDescription(Long proposalId, String outputPath)`: Saves description to file

3. **Domain Layer:**
   - `com.shodrone.showProposalManagement.domain.ShowProposal`: Entity representing a show proposal
   - `com.shodrone.showProposalManagement.domain.ShowProposalFigure`: Entity representing a figure
   - `com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration`: Entity representing drone configuration

4. **Persistence Layer:**
   - `ShowProposalRepository`: Used by controller to:
     - Find proposals by status
     - Find proposals by ID
   - `CustomerRepository`: Used to find customer information

---

## 6. Integration/Demonstration

1. Ensure the `GenerateShowDescriptionAction` is correctly registered in `MainMenu.java`:
   ```java
   // In MainMenu.java
   private Menu buildProposalsMenu() {
       final Menu menu = new Menu("📝 Proposals");
       // ... other items
       menu.addItem(GENERATE_DESCRIPTION_OPTION, "📄 Generate description", new GenerateShowDescriptionAction());
       return menu;
   }
   ```

## 7. Observations

- The domain model focuses on the core entities and their relationships, without exposing implementation details.
- The `ShowProposal` is the root entity that aggregates all related entities.
- The `ShowProposalFigure` represents a figure in the proposal, with a reference to the `Figure` entity.
- The `ProposedDroneConfiguration` represents the drone configuration, with a reference to the `DroneModel` entity.
- The relationship between `ShowProposal` and `ShowRequest` is one-to-one, as each proposal originates from one request.
- The domain model follows the principles of Domain-Driven Design, with clear boundaries and relationships.
- The model is designed to support the business rules and constraints of show description generation. 