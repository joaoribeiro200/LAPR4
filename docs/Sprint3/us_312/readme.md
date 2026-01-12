# US 312 - Add figures to a proposal

## 1. Context

This user story enables a CRM Collaborator to enrich a show proposal by incorporating existing, active figures. A key aspect of this functionality is the requirement to map each drone type needed by a figure to a specific drone model available within the show proposal. This ensures that the proposal accurately reflects both the artistic content and the technical drone requirements for the show.

### 1.1 List of issues

**Analysis:**
-   Determine how to allow a CRM Collaborator to add an existing figure to a show proposal.
-   Ensure the system validates that only figures in "ACTIVE" status can be selected.
-   Ensure the system validates that only show proposals in "DRAFT" status can have figures added.
-   Ensure the system enforces the rule that a figure may not appear in two consecutive positions within a show proposal.

**Design:**
-   Define the interaction between the UI, controller, and repository.
-   Ensure the domain model supports adding a figure to a show proposal, including the mapping of drone types to drone models.

**Implementation:**
-   Implement the `AddFigureToShowProposalUI`, `AddFigureToShowProposalController`, and repository methods.
-   Ensure the `ShowProposal` domain class supports adding a configured figure with drone assignments.
-   Ensure the `Figure` domain class supports checking its status and required drone types.
-   Ensure the `DroneAssignment` entity is correctly implemented to link drone types to drone models.
-   Ensure the `ShowProposalFigure` entity is correctly implemented to represent a figure in a proposal with its drone assignments.

**Test:**
- Unit tests for `ShowProposalFigure`
- Unit tests for `DroneAssignment`
- Unit tests for `AddFigureToShowProposalController`


---

## 2. Requirements

**US312** - As a CRM Collaborator, I want to add one of the available figures to a show proposal.

**Acceptance Criteria:**
-   Only show proposals in "DRAFT" status can have figures added. This is checked in `AddFigureToShowProposalController` and `ShowProposal.addConfiguredFigure()`.
-   Only figures marked as "ACTIVE" can be selected. This is enforced by `AddFigureToShowProposalController.getActiveFigures()` and checked in `ShowProposal.addConfiguredFigure()`.
-   A figure may appear multiple times in a show proposal, but not in two consecutive positions. This rule is enforced by the `ShowProposal.addConfiguredFigure()` method.
-   For each figure added, the system must allow the user to establish a relationship (mapping) between each drone type required by the figure and the drone models available in the selected show proposal.
-   The system must persist the added figure, along with its drone type-to-model assignments, within the show proposal. This is handled by saving the `ShowProposal` aggregate.
-   If a selected figure requires drone types, but the selected show proposal has no drone models defined, the user should be informed by the UI (`AddFigureToShowProposalUI`) and prevented from adding the figure until models are specified for the proposal.
-   The user should be able to add multiple figures to the same proposal in one session, as facilitated by the loop in `AddFigureToShowProposalUI`.
-   All required drone types for a selected figure must be successfully mapped to a drone model from the proposal. If any mapping is missing or a selected model is invalid, the figure addition should fail.

**Dependencies/References:**
-   **US310 (Create Show Proposal):** A show proposal must exist (e.g., created via "Register Proposal" - US310, `CreateShowProposalAction`).
-   **US311 (Add drones to proposal):** The show proposal must have drone models available (e.g., created via "Add Drone Models to Proposal" - US311, `AddDroneModelsToProposalAction`).
-   **US233 (Add figure to the catalogue):** Figures must exist in the system (e.g., created via "Add Figure to Catalogue" - US233, `AddFigureToCatalogueAction`).


**Client clarifications:**

*__First block of questions__*
-   **Question:** Gostava de esclarecer os conceitos de "drone's model" (secção 3.1.3) e "drone brand/type" (secção 3.1.5)? Além disso, quais seriam as implicações destes conceitos no processo de teste e geração dos scripts.
     - **Answer:** "Drone model" e "drone type" serão a mesma coisa.

    
-   **Question:** Peço desculpa pelo incómodo, mas no enunciado (pág. 9) está escrito o seguinte: "To generate the drone's code for a figure, one has to supply the actual drone model for each element. The same model can be supplied for all drone types, i.e., use a single drone model in the show." Então só para confirmar "drone type" e "drone model" são mesma coisa?
    - **Answer:** Os termos usados pela empresa podem ter diferentes significados em contextos distintos. No caso das figuras, a cada drone type da figura temos de fazer corresponder um drone model. É assim que vai poder gerar o código para os drones utilizados.


-   **Question:** Boa Tarde,
Relativamente a esta resposta comparativamente à anterior, queria perceber se existe uma contradição. Então o Drone Type e o Drone Model não serão a mesmo coisa, certo?
Pelo meu entender, dentro de cada Drone Model, vai existir um Drone Type. Por exemplo, um Drone poderá ter um modelo e dentro desse modelo várias funcões. Estou correto ?
    - **Answer:** Boa tarde,"Pelo meu entender, dentro de cada Drone Model, vai existir um Drone Type. Por exemplo, um Drone poderá ter um modelo e dentro desse modelo várias funcões. Estou correto ?"Acho que discordo totalmente. Está a baralhar tudo. Mais uma vez, no caso das figuras, a cada drone type da figura temos de fazer corresponder um drone model. É assim que vai poder gerar o código para os drones utilizados.

[https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=35138](https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=35138)

*__Second block of questions__*

-   **Question:** Podemos considerar que uma figura tem associada um conjunto de drone Models, sendo estes capazes de representar essa figura no show, ou pode ser representada por qualquer drone Model?
    - **Answer:** Não percebi.

-   **Question:** É nos dito que temos de associar o drone type de uma figura aos Drone Models utilizados no show. A minha dúvida é se podemos considerar que, para uma figura, esta pode ter os seus drone types serem representados por qualquer Drone Model ou existe um conjunto de Drone Models específicos que podem ser utilizados para uma dada figura.
    -**Answer:** A associação é feita pelo CRM Collaborator. Não vejo nada escrito sobre restrições a modelos específicos. Acho que está a inventar. 

[https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=36326](https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=36326)
   

*__Third block of questions__*

-   **Question:** Um dos requisitos desta US é "For each figure, it must be established the relation between each drone type in the figure and the drone models in the show."
    Inicialmente interpretei como se só pudesse adicionar uma figura a um show, se os tipos de drones da figura forem iguais aos tipos dos drones do show. Mas como cada show proposal tem mais de uma figura, também terá diferentes modelos de drones.
Ao que certo se refere esta relação pedida ?

    - **Answer:** O Google Translate traduziu assim: "Para cada figura, deve ser estabelecida a relação entre cada tipo de drone da figura e os modelos de drones do espetáculo."Olhando para os ficheiros de exemplo das figuras, verifica-se que estão lá definidos "Drone Types". E cada Show Proposal terá um conjunto de modelos. É preciso fazer essa associação para cada figura.

[https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=36305](https://moodle.isep.ipp.pt/mod/forum/discuss.php?d=36305)


___

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
-   **`ShowProposal`**: The aggregate root representing the proposal. It maintains a list of `ShowProposalFigure` objects, its status (e.g., `DRAFT`), and a list of `ProposedDroneConfiguration` (available drone models for the show). The method `addConfiguredFigure(Figure figure, Map<DroneType, DroneModel> droneAssignments)` is central to this US.
-   **`Figure`**: Represents a pre-designed drone formation. It has a status (`FigureStatus.ACTIVE`), a description, and a `Set<DroneType>` indicating the types of drones it requires.
-   **`ShowProposalFigure`**: An entity linking a `Figure` to a `ShowProposal` at a specific `positionInShow`. It holds the `DroneAssignment`s for that specific instance of the figure in the proposal.
-   **`DroneAssignment`**: An entity that maps a `DroneType` (required by the `Figure` within a `ShowProposalFigure`) to a specific `DroneModel` (available in the `ShowProposal`).
-   **`DroneType`**: A classification of a drone (e.g., "Small Quadcopter Type A").
-   **`DroneModel`**: A specific make and model of a drone (e.g., "DJI Mavic 3").
-   **`ProposedDroneConfiguration`**: Links a `DroneModel` and its quantity to a `ShowProposal`.

![Domain model](png\domain-model\us312-domain-model.png)
---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                                    | Answer                                                        |
|----------------|---------------------------------------------------------------------------------------------|---------------------------------------------------------------|
| Step 1         | ...interacting with the CRM Collaborator?                                                   | `AddFigureToShowProposalUI`                                   |
|                | ...activating the UI from the menu?                                                         | `AddFigureToShowProposalAction`                               |
| Step 2         | ...coordinating the overall use case?                                                       | `AddFigureToShowProposalController`                           |
|                | ...retrieving modifiable (DRAFT) show proposals?                                            | `AddFigureToShowProposalController`                           |
|                | ...retrieving active figures?                                                               | `AddFigureToShowProposalController`                           |
|                | ...retrieving the drone models available for a specific show proposal?                      | `AddFigureToShowProposalController`                           |
| Step 3         | ...validating inputs (e.g., figure is active, proposal is DRAFT)?                           | `AddFigureToShowProposalController` / `ShowProposal` (Domain) |
|                | ...processing the addition of a figure and its drone assignments to a proposal?             | `AddFigureToShowProposalController`                           |
| Step 4         | ...persisting the updated `ShowProposal` with the new figure configuration?                 | `ShowProposalRepository` (via Controller)                     |
|                | ...finding `Figure` entities?                                                               | `FigureRepository` (via Controller)                           |
|                | ...finding `DroneModel` entities?                                                           | `DroneModelRepository` (via Controller)                       |
| Step 5         | ...encapsulating the logic for adding a configured figure to itself (incl. business rules)? | `ShowProposal` (Domain Entity)                                |
|                | ...representing a figure's instance and its drone assignments in a proposal?                | `ShowProposalFigure`, `DroneAssignment` (Domain Entities)     |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US312 - System Sequence Diagram](png/system-sequence-diagram/us312-ssd.png)

#### Class Diagram

*(`AddFigureToShowProposalUI`) ---uses---> (`AddFigureToShowProposalController`)*
*(`AddFigureToShowProposalController`) ---uses---> (`ShowProposalRepository`, `FigureRepository`, `DroneModelRepository`)*
*(`AddFigureToShowProposalController`) ---interacts with---> (`ShowProposal`, `Figure`, `DroneType`, `DroneModel`)*
*(`ShowProposal`) ---contains---> (`ShowProposalFigure`)*
*(`ShowProposalFigure`) ---references---> (`Figure`)*
*(`ShowProposalFigure`) ---contains---> (`DroneAssignment`)*
*(`DroneAssignment`) ---references---> (`DroneType`, `DroneModel`)*

![US312 - Class Diagram](png/class-diagram/us312-class-diagram.png)

### 4.2. Acceptance Tests 

From `ShowProposalFigureTest.java`:

**Verifies successful creation of `ShowProposalFigure` with valid arguments**
```java
@Test
void constructor_Success_WithValidArguments() {
    // Act
    ShowProposalFigure showProposalFigure = new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);

    // Assert
    assertNotNull(showProposalFigure);
    assertEquals(mockProposal, showProposalFigure.getProposal());
    assertEquals(mockFigure, showProposalFigure.getFigure());
    assertEquals(positionInShow, showProposalFigure.getPositionInShow());
    assertEquals(1, showProposalFigure.getDroneAssignments().size(), "Should have one drone assignment");
    DroneAssignment assignment = showProposalFigure.getDroneAssignments().get(0);
    assertEquals(mockDroneType1, assignment.getFigureDroneType());
    assertEquals(mockDroneModel1, assignment.getAssignedShowDroneModel());
}
````
**Verifies ShowProposalFigure constructor throws exception if an assignment is missing for a required drone typ**
````java
@Test
void constructor_ThrowsException_WhenAssignmentIsMissing() {
    // Arrange
    requiredDroneTypes.add(mockDroneType2);
    when(mockFigure.getRequiredDroneTypes()).thenReturn(requiredDroneTypes);

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
    });
    assertTrue(exception.getMessage().contains("All required drone types for the figure must be assigned."));
}
````

**Verifies ShowProposalFigure constructor throws exception if an extra, non-required drone type is provided in assignments**
````java
@Test
void constructor_ThrowsException_WhenExtraAssignmentIsProvided() {
    // Arrange
    validAssignments.put(mockDroneType2, mockDroneModel2);

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
    });
    assertTrue(exception.getMessage().contains("Only required drone types for the figure can be assigned."));
}
````

**Verifies ShowProposalFigure constructor throws exception for null proposal**
````java
@Test
void constructor_ThrowsException_ForNullProposal() {
    assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(null, mockFigure, positionInShow, validAssignments);
    });
}
````

**Verifies ShowProposalFigure constructor throws exception for null figure**
````java
@Test
void constructor_ThrowsException_ForNullFigure() {
    assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, null, positionInShow, validAssignments);
    });
}
````

**Verifies ShowProposalFigure constructor throws exception for null assignments map**
````java
@Test
void constructor_ThrowsException_ForNullAssignments() {
    assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, mockFigure, positionInShow, null);
    });
}
````

**Verifies ShowProposalFigure constructor throws exception for negative position**
````java
@Test
void constructor_ThrowsException_ForNegativePosition() {
    assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, mockFigure, -1, validAssignments);
    });
}
````

**Verifies ShowProposalFigure constructor throws exception for null drone model in an assignment**
````java
@Test
void constructor_ThrowsException_ForNullDroneModelInAssignment() {
    // Arrange
    validAssignments.put(mockDroneType1, null);

    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> {
        new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
    });
}
````

From `DroneAssignmentTest.java`:

**Verifies successful creation of DroneAssignment with valid arguments**
````java
@Test
void constructor_Success_WithValidArguments() {
    // Act
    DroneAssignment assignment = new DroneAssignment(mockDroneType, mockDroneModel, mockShowProposalFigure);

    // Assert
    assertNotNull(assignment);
    assertEquals(mockDroneType, assignment.getFigureDroneType());
    assertEquals(mockDroneModel, assignment.getAssignedShowDroneModel());
    assertEquals(mockShowProposalFigure, assignment.getShowProposalFigure());
}
````

**Verifies DroneAssignment constructor throws exception for null drone type**
````java
@Test
void constructor_ThrowsException_ForNullDroneType() {
    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new DroneAssignment(null, mockDroneModel, mockShowProposalFigure);
    });
    assertEquals("Figure drone type cannot be null for assignment.", exception.getMessage());
}
````

**Verifies DroneAssignment constructor throws exception for null drone model**
````java
@Test
void constructor_ThrowsException_ForNullDroneModel() {
    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new DroneAssignment(mockDroneType, null, mockShowProposalFigure);
    });
    assertEquals("Assigned show drone model cannot be null for assignment.", exception.getMessage());
}
````

**Verifies DroneAssignment constructor throws exception for null show proposal figure**
````java
@Test
void constructor_ThrowsException_ForNullShowProposalFigure() {
    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
        new DroneAssignment(mockDroneType, mockDroneModel, null);
    });
    assertEquals("ShowProposalFigure cannot be null for assignment.", exception.getMessage());
}
````

From `AddFigureToShowProposalControllerTest.java`:

**Verifies getModifiableShowProposals returns only DRAFT proposals**
````java
@Test
void getModifiableShowProposals_ShouldReturnOnlyDraftProposals() {
    // Arrange: Use try-with-resources to manage the lifecycle of static mocks
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

        // 1. Configure static mocks to return our mock objects
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);

        // 2. Configure the repository factory to return our mock repositories
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

        // 3. Instantiate the controller *after* static mocks are configured
        controller = new AddFigureToShowProposalController();

        // 4. Arrange test-specific mock data
        ShowProposal mockDraftProposal = mock(ShowProposal.class);
        when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        ShowProposal mockSentProposal = mock(ShowProposal.class);
        when(mockSentProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);

        List<ShowProposal> allProposals = Arrays.asList(mockDraftProposal, mockSentProposal);
        when(proposalRepo.findAll()).thenReturn(allProposals);

        // Act
        List<ShowProposal> result = controller.getModifiableShowProposals();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size(), "Should only return one proposal");
        assertEquals(mockDraftProposal, result.get(0), "The returned proposal should be the DRAFT one");
        verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }
}
````

**Verifies successful addition of a figure to a proposal**
````java
@Test
void addFigureToProposal_Success() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

        controller = new AddFigureToShowProposalController();

        Long proposalId = 1L;
        Long figureId = 10L;
        Long droneTypeId = 100L;
        Long droneModelId = 1000L;

        Map<Long, Long> droneAssignments = Collections.singletonMap(droneTypeId, droneModelId);

        ShowProposal mockDraftProposal = mock(ShowProposal.class);
        when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        Figure mockActiveFigure = mock(Figure.class);
        when(mockActiveFigure.isActive()).thenReturn(true);
        DroneType mockDroneType1 = mock(DroneType.class);
        DroneModel mockDroneModel1 = mock(DroneModel.class);
        Set<DroneType> requiredTypes = Collections.singleton(mockDroneType1);

        when(proposalRepo.ofIdentity(proposalId)).thenReturn(Optional.of(mockDraftProposal));
        when(figureRepo.ofIdentity(figureId)).thenReturn(Optional.of(mockActiveFigure));
        when(mockActiveFigure.getRequiredDroneTypes()).thenReturn(requiredTypes);
        when(mockDroneType1.identity()).thenReturn(droneTypeId);
        when(droneModelRepo.ofIdentity(droneModelId)).thenReturn(Optional.of(mockDroneModel1));
        when(proposalRepo.save(any(ShowProposal.class))).thenReturn(mockDraftProposal);

        // Act
        ShowProposal result = controller.addFigureToProposal(proposalId, figureId, droneAssignments);

        // Assert
        assertNotNull(result);
        verify(mockDraftProposal, times(1)).addConfiguredFigure(eq(mockActiveFigure), anyMap());
        verify(proposalRepo, times(1)).save(mockDraftProposal);
    }
}
````

**Verifies addFigureToProposal throws exception if proposal is not modifiable (not DRAFT)**
````java
@Test
void addFigureToProposal_ThrowsException_WhenProposalNotModifiable() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

        controller = new AddFigureToShowProposalController();

        ShowProposal mockSentProposal = mock(ShowProposal.class);
        when(mockSentProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);
        Figure mockActiveFigure = mock(Figure.class);
        when(mockActiveFigure.isActive()).thenReturn(true);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockSentProposal));
        when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockActiveFigure));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            controller.addFigureToProposal(2L, 10L, Collections.emptyMap());
        });
        assertEquals("Proposal is not modifiable.", exception.getMessage());
    }
}
````

**Verifies addFigureToProposal throws exception if figure is not active**
````java
@Test
void addFigureToProposal_ThrowsException_WhenFigureIsNotActive() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

        controller = new AddFigureToShowProposalController();

        ShowProposal mockDraftProposal = mock(ShowProposal.class);
        when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        Figure mockInactiveFigure = mock(Figure.class);
        when(mockInactiveFigure.isActive()).thenReturn(false);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockDraftProposal));
        when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockInactiveFigure));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            controller.addFigureToProposal(1L, 11L, Collections.emptyMap());
        });
        assertEquals("Figure is not active.", exception.getMessage());
    }
}
````

**Verifies addFigureToProposal throws exception if proposal is not found**
````java
@Test
void addFigureToProposal_ThrowsException_WhenProposalNotFound() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);
        controller = new AddFigureToShowProposalController();

        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            controller.addFigureToProposal(99L, 10L, Collections.emptyMap());
        });
    }
}
````

**Verifies addFigureToProposal throws exception if figure is not found**
````java
@Test
void addFigureToProposal_ThrowsException_WhenFigureNotFound() {
    try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
         MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

        mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
        mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
        when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
        when(repositoryFactory.figures()).thenReturn(figureRepo);
        when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);
        controller = new AddFigureToShowProposalController();

        ShowProposal mockDraftProposal = mock(ShowProposal.class);
        when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
        when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockDraftProposal));
        when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            controller.addFigureToProposal(1L, 99L, Collections.emptyMap());
        });
    }
}
````

---

## 5. Implementation

Key components involved:

1.  **UI Layer (`com.shodrone.presentation.ShowProposal` package):**
   *   `AddFigureToShowProposalUI`: Handles user interaction for:
      *   Displaying and selecting a modifiable `ShowProposal` (using `SelectWidget`).
      *   Displaying and selecting an active `Figure` (using `SelectWidget`).
      *   For each `DroneType` in `selectedFigure.getRequiredDroneTypes()`, guiding the user to select a `DroneModel` from those available in `selectedProposal.getProposedDroneModels()` (using `SelectWidget`).
      *   Handles the loop for adding multiple figures.
   *   `AddFigureToShowProposalAction`: Integrates the UI into the main menu (`MainMenu.java` under "Show Management").

2.  **Application Layer (`com.shodrone.showProposalManagement.application` package):**
   *   `AddFigureToShowProposalController`:
      *   `getModifiableShowProposals()`: Fetches `ShowProposal` entities with `ProposalStatus.DRAFT` from `ShowProposalRepository`. It eagerly loads related collections like `proposedDroneModels` and `figures` to prevent lazy loading issues in the UI.
      *   `getActiveFigures()`: Fetches `Figure` entities with `status == FigureStatus.ACTIVE` from `FigureRepository`.
      *   `getDroneModelsFromProposal(ShowProposal proposal)`: Extracts `DroneModel`s from the `proposal.getProposedDroneModels()` collection.
      *   `addFigureToProposal(Long proposalId, Long figureId, Map<Long, Long> droneAssignments)`:
         *   Retrieves `ShowProposal` and `Figure` by ID.
         *   Validates `Figure` is active and `ShowProposal` is DRAFT.
         *   Resolves `droneAssignments` (Map<DroneTypeID, DroneModelID>) into a `Map<DroneType, DroneModel>`.
         *   Calls `proposal.addConfiguredFigure(figure, resolvedAssignments)`.
         *   Saves the updated `proposal` using `ShowProposalRepository`.

3.  **Domain Layer:**
   *   `com.shodrone.showProposalManagement.domain.ShowProposal`:
      *   `addConfiguredFigure(Figure figure, Map<DroneType, DroneModel> droneAssignments)`:
         *   Checks if the figure is active.
         *   Checks the "no consecutive identical figures" rule by comparing with the last figure in `configuredFigures`.
         *   Validates that all `figure.getRequiredDroneTypes()` are present and non-null in `droneAssignments`.
         *   Validates that `droneAssignments` does not contain types not required by the figure.
         *   Creates a new `ShowProposalFigure` with the figure, its position, and the resolved `droneAssignments`, and adds it to its `configuredFigures` list.
   *   `com.shodrone.showProposalManagement.domain.ShowProposalFigure`: Entity representing an instance of a `Figure` within a `ShowProposal`, including its `positionInShow` and a list of `DroneAssignment`s.
   *   `com.shodrone.showProposalManagement.domain.DroneAssignment`: Entity linking a `DroneType` (required by the figure instance) to an assigned `DroneModel`.
   *   `com.shodrone.figureManagement.domain.Figure`: Contains `description`, `status` (e.g., `ACTIVE`), and `getRequiredDroneTypes()` which returns a `Set<DroneType>`.
   *   `com.shodrone.dronemanagement.domain.DroneType`: Represents a drone type.
   *   `com.shodrone.dronemanagement.domain.DroneModel`: Represents a specific drone model.
   *   `com.shodrone.showProposalManagement.enums.ProposalStatus`: Defines states like `DRAFT`.

4.  **Persistence Layer (`repository` and `infrastructure.persistence` packages):**
   *   `ShowProposalRepository`: Used by `AddFigureToShowProposalController` to find `ShowProposal`s (e.g., `findAll`, `ofIdentity`) and save them.
   *   `FigureRepository`: Used by `AddFigureToShowProposalController` to find figures, specifically `findActiveFigures()`.
   *   `DroneModelRepository`: Used by `AddFigureToShowProposalController` to find `DroneModel`s when resolving assignments.

---

## 6. Integration/Demonstration

1.  Ensure the `AddFigureToShowProposalAction` is correctly registered in `MainMenu.java` within the `buildShowMenu()` method:
    ```java
    // In MainMenu.java
    private Menu buildShowMenu() {
        final Menu showMenu = new Menu("🎆 Show Management");
        // ... other items
        showMenu.addItem(CRM_ADD_FIGURE_TO_SHOW_PROPOSAL_OPTION, "➕ Add Figure to Show Proposal", new AddFigureToShowProposalAction());
        // ... other items
        return showMenu;
    }
    ```
2.  To demonstrate, a CRM Collaborator would:
    a.  Log in with appropriate permissions (`CRM_COLLABORATOR` or `POWER_USER`).
    b.  Navigate to "🎆 Show Management" -> "➕ Add Figure to Show Proposal".
    c.  The UI (`AddFigureToShowProposalUI`) will list modifiable (DRAFT) show proposals. Select one.
    *   *Pre-condition:* A DRAFT `ShowProposal` must exist, preferably with some `ProposedDroneConfiguration`s (drone models specified for the proposal).
    d.  The UI will list "ACTIVE" figures. Select one.
    *   *Pre-condition:* "ACTIVE" `Figure`s must exist, with defined `requiredDroneTypes`.
    e.  If the selected figure has required drone types, for each `DroneType`, the UI will prompt to select a `DroneModel` from the list of models available in the chosen `ShowProposal`. Make selections.
    f.  Confirm the addition. The UI should indicate success or failure.
    g.  The UI will ask if the user wants to add another figure to the *same* proposal.
3.  The result can be verified by:
    a.  Using "📋 List Show Proposals" (`ListShowProposalsUI`), which should display the added figures and their details for the modified proposal.
    b.  Inspecting the database tables: `show_proposals`, `show_proposal_figures`, and `drone_assignments`.

---

## 7. Observations

-   The `AddFigureToShowProposalController` orchestrates the use case, fetching necessary data and delegating domain logic to the `ShowProposal` entity.
-   The `AddFigureToShowProposalUI` provides a step-by-step guided process for the user, leveraging `SelectWidget` for selections.
-   Domain logic, such as the "no consecutive identical figures" rule and validation of drone assignments against figure requirements, is correctly placed within the `ShowProposal` aggregate and its `addConfiguredFigure` method.
-   Eager fetching in `AddFigureToShowProposalController.getModifiableShowProposals()` is crucial to avoid `LazyInitializationException` when accessing proposal details (like drone models and existing figures) in the UI layer.
-   The mapping from `DroneType` (required by `Figure`) to `DroneModel` (available in `ShowProposal`) is implemented through the `DroneAssignment` entity, which is part of the `ShowProposalFigure`.
-   The `identity()` method is consistently used across domain entities (`Figure`, `DroneType`, `DroneModel`, `ShowProposal`) for retrieving their unique identifiers, which are then used in UI selections and controller logic.