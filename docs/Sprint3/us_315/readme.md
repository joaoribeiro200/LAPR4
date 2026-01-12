# US 315 - Add Video to Show Proposal

## 1. Context

This user story enables a CRM Collaborator to add a video of the simulated show to a proposal. The video is added through a link (e.g., YouTube link) that points to the simulation video. 

### 1.1 List of issues

**Analysis:**
- Determine how to associate a video link with a proposal
- Ensure proper validation of video links
- Handle link storage and retrieval
- Validate link format and accessibility

**Design:**
- Define the interaction between the UI, controller, and repository
- Design the video link association mechanism
- Ensure the domain model supports video links
- Implement proper validation
- Implement status update mechanism

**Implementation:**
- Implement the `AddVideoToProposalUI`, `AddVideoToProposalController`, and repository methods
- Ensure the `ShowProposal` domain class supports video links
- Implement link validation logic
- Implement status update logic

**Test:**
- Unit tests for video link association
- Integration tests for link validation
- Tests for status updates

---

## 2. Requirements

**US315** - As a CRM Collaborator, I want to add a video of the simulated show to a proposal, so that the customer can see how the show will look.

**Acceptance Criteria:**
- The system must allow a CRM Collaborator to add a video link to a proposal
- The link must be properly validated (format and accessibility)
- The video link must be associated with the proposal
- The user must be informed if the link is invalid
- The user must be informed if the proposal is not found
- The system must validate user access rights

**Dependencies/References:**
- US310 (Create Show Proposal)
- Video hosting service (e.g., YouTube)
- Link validation service

**Client clarifications:**
No questions asked.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`ShowProposal`**: Represents a show proposal with:
  - Video link
  - Status
  - Other proposal details
- **`VideoLink`**: Represents a video link with:
  - URL
  - Validation status
- **`ProposalStatus`**: Enum representing proposal states

![Domain model](png/domain-model/us315_domain_model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                      | Answer                                            |
|----------------|-------------------------------------------------------------------------------|---------------------------------------------------|
| Step 1         | ...interacting with the CRM Collaborator?                                     | `AddVideoToProposalUI`                           |
|                | ...activating the UI from the menu?                                           | `AddVideoToProposalAction`                       |
| Step 2         | ...coordinating the overall use case?                                         | `AddVideoToProposalController`                   |
|                | ...validating the video link?                                                 | `LinkValidator` (via Controller)                 |
| Step 3         | ...updating the proposal?                                                     | `ShowProposalRepository` (via Controller)        |
| Step 4         | ...updating the status?                                                       | `ShowProposal` (updateStatus)                    |
| Step 5         | ...displaying the result?                                                     | `AddVideoToProposalUI`                           |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US315 - System Sequence Diagram](png/system-sequence-diagram/us315-ssd.png)

#### Class Diagram

![US315 - Class Diagram](png/class-diagram/us315-class-diagram.png)

### 4.2. Acceptance Tests

From `ShowProposalTest.java`:

**Verifies successful setting of simulation video link**
```java
@Test
void testSetSimulationVideoLink() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    proposal.setSimulationVideoLink("http://video.com");
    assertEquals("http://video.com", proposal.getSimulationVideoLink());
}
```

**Verifies successful sending to customer**
```java
@Test
void testSendToCustomer_Success() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    proposal.sendToCustomer();
    assertEquals(ProposalStatus.SENT_TO_CUSTOMER, proposal.getStatus());
}
```

**Verifies exception is thrown when trying to send to customer twice**
```java
@Test
void testSendToCustomer_InvalidStatus() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    proposal.sendToCustomer();
    assertThrows(IllegalStateException.class, proposal::sendToCustomer);
}
```

**Verifies successful marking as accepted**
```java
@Test
void testMarkAsAccepted_Success() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    proposal.sendToCustomer();
    proposal.markAsAcceptedByCustomer("Test feedback", "test@email.com");
    proposal.markAsAccepted();
    assertEquals(ProposalStatus.SCHEDULED, proposal.getStatus());
}
```

**Verifies exception is thrown when trying to mark as accepted in wrong status**
```java
@Test
void testMarkAsAccepted_InvalidStatus() {
    ShowProposal proposal = new ShowProposal(showRequest, 5);
    assertThrows(IllegalStateException.class, () -> proposal.markAsAccepted());
}
```

From `AddVideoToProposalControllerTest.java`:

**Verifies successful addition of video to proposal**
```java
@Test
void ensureVideoIsAddedToProposalSuccessfully() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        
        controller = new AddVideoToProposalController();
        
        ShowProposal mockProposal = mock(ShowProposal.class);
        when(mockProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockProposal));
        
        String videoLink = "https://youtube.com/watch?v=example";
        
        ShowProposal result = controller.addVideoToProposal(1L, videoLink);
        
        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(mockProposal).addSimulationVideoLink(videoLink);
        verify(proposalRepo).save(mockProposal);
    }
}
```

**Verifies exception is thrown when proposal is not in correct status**
```java
@Test
void ensureExceptionIsThrownWhenProposalNotInCorrectStatus() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        
        controller = new AddVideoToProposalController();
        
        ShowProposal mockProposal = mock(ShowProposal.class);
        when(mockProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockProposal));
        
        String videoLink = "https://youtube.com/watch?v=example";
        
        assertThrows(IllegalStateException.class, () -> {
            controller.addVideoToProposal(1L, videoLink);
        });
    }
}
```
---

## 5. Implementation

Key components involved:

1. **UI Layer (`com.shodrone.presentation.proposals` package):**
   - `AddVideoToProposalUI`: Handles user interaction for:
     - Selecting a proposal
     - Entering video link
     - Displaying validation results
     - Showing success/error messages
   - `AddVideoToProposalAction`: Integrates the UI into the main menu

2. **Application Layer (`com.shodrone.proposals.application` package):**
   - `AddVideoToProposalController`:
     - `addVideoToProposal(Long proposalId, String videoLink)`:
       - Validates user authorization (must be CRM_COLLABORATOR)
       - Validates video link format and accessibility
       - Updates proposal with video link
       - Returns success/failure

3. **Domain Layer:**
   - `com.shodrone.showProposalManagement.domain.ShowProposal`: Entity representing a show proposal
   - `com.shodrone.showProposalManagement.domain.VideoLink`: Value object representing a video link
4. **Persistence Layer:**
   - `ShowProposalRepository`: Used by `AddVideoToProposalController` to:
     - Find proposals by ID
     - Update proposal video link

---

## 6. Integration/Demonstration

1. Ensure the `AddVideoToProposalAction` is correctly registered in `MainMenu.java`:
   ```java
   // In MainMenu.java
   private Menu buildProposalsMenu() {
       final Menu menu = new Menu("📝 Proposals");
       // ... other items
       menu.addItem(ADD_VIDEO_OPTION, "🎥 Add video", new AddVideoToProposalAction());
       return menu;
   }
   ```

## 7. Observations

- The domain model focuses on the core entities and their relationships, without exposing implementation details.
- The `ShowProposal` is the root entity that aggregates all related entities.
- The `VideoLink` represents the simulation video link associated with a proposal.
- The relationship between `ShowProposal` and `VideoLink` is one-to-one, as each proposal can have one video link.
- The `ProposalStatus` enum represents the different states a proposal can be in, including `VIDEO_ADDED`.
- The domain model follows the principles of Domain-Driven Design, with clear boundaries and relationships.
- The model is designed to support the business rules and constraints of video link management in proposals.