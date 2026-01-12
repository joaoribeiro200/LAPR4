# US 245 - Add figure category

## 1. Context

### 1.1 List of issues

**Analysis:**
- Determine how to allow a Show Designer to register a new figure category.
- Ensure the system validates the uniqueness of the category name.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports creating a new category with a unique name.

**Implementation:**
- Implement the `RegisterFigureCategoryUI`, `CreateFigureCategoryController`, and repository methods.
- Ensure the `FigureCategory` domain class supports creation with validation.

**Test:**
- Unit tests for `FigureCategory`
- Unit tests for `CreateFigureCategoryController`

---

## 2. Requirements

**US245** - As a Show Designer, I want to add a figure category to the figure category catalogue.

**Acceptance Criteria:**
- The category name must be unique (not case sensitive).
- The system must persist the new figure category in the database.

**Dependencies/References:**
- US246 - Edit figure category - As there needs to be a category to edit.
- US247 - List figure categories - To verify the existence of categories.
- US248 - Deactivate/Activate figure categories - To ensure categories are active or inactive.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The domain model includes the `FigureCategory` entity, which has the following attributes:
- `id`: Unique identifier for the category.
- `name`: The name of the category, represented as a `CategoryName` value object.
- `status`: The status of the category (`ACTIVE` or `INACTIVE`).

The `FigureCategory` class includes a constructor to create a new category and ensures the name is unique.

![US245 - Domain Model](png/domain-model/us245_domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?            | Answer                         |
|----------------|-----------------------------------------------------|--------------------------------|
| Step 1         | ...interacting with the user?                       | `RegisterFigureCategoryUI`     |
|                | ...activating the UI?                               | `RegisterFigureCategoryAction` |
| Step 2         | ...coordinating the user story?                     | `CreateFigureCategoryController` |
|                | ...creating the Figure Category?                    | `CreateFigureCategoryController` |
| Step 3         | ...registering the Figure Category in the database? | `JpaFigureCategoryRepository`  |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US245 - System Sequence Diagram](png/system-sequence-diagram/us245-ssd.png)

#### Class Diagram

The class diagram includes the following key classes:
- `RegisterFigureCategoryUI`: Handles user interaction.
- `CreateFigureCategoryController`: Coordinates the creation process.
- `FigureCategoryRepository`: Provides access to the database.
- `FigureCategory`: Represents the domain entity.

![US245 - Class Diagram](png/class-diagram/us245-class-diagram.png)

### 4.2. Acceptance Tests

**Verifies it is possible to change it to DTO**

````java
@Test
    public void testToDTO() {
        FigureCategory category = new FigureCategory(new CategoryName("Test Category"));
        FigureCategoryDTO dto = category.toDTO();

        assertNotNull(dto);
        assertEquals("Test Category", dto.getName());
        assertEquals("ACTIVE", dto.getStatus());
    }
````
**Verifies unauthorized user cannot create a category**
````java
@Test
void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
    doThrow(UnauthorizedException.class).when(authz)
            .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    FigureCategoryDTO dto = mock(FigureCategoryDTO.class);

    assertThrows(UnauthorizedException.class, () -> {
        victim.createFigureCategory(dto);
    });

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
}
````

**Verifies duplicate category names are not allowed**

````java
@Test
void shouldThrowIntegrityViolationExceptionWhenCategoryAlreadyExistsInRepository() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    CategoryName categoryNameVO = new CategoryName("Test Category");
    when(repository.findByName(categoryNameVO)).thenReturn(Optional.of(mock(FigureCategory.class)));

    FigureCategoryDTO dto = mock(FigureCategoryDTO.class);
    when(dto.getName()).thenReturn(categoryNameVO.name());

    assertThrows(IntegrityViolationException.class, () -> {
        victim.createFigureCategory(dto);
    });

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findByName(categoryNameVO);
}
````

**Verifies successful creation of a valid category**

````java
@Test
void shouldSuccessfullyCreateValidFigureCategory() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    CategoryName categoryNameVO = new CategoryName("Test Category");
    when(repository.findByName(categoryNameVO)).thenReturn(Optional.empty());

    FigureCategoryDTO dto = new FigureCategoryDTO(
            null,
            categoryNameVO.name(),
            "ACTIVE",
            null,
            null
    );

    FigureCategory savedEntity = new FigureCategory(categoryNameVO);
    savedEntity.status = FigureCategoryStatus.valueOf(dto.getStatus());
    when(repository.save(savedEntity)).thenReturn(savedEntity);

    FigureCategoryDTO result = victim.createFigureCategory(dto);

    assertEquals(categoryNameVO.name(), result.getName());
    assertEquals(FigureCategoryStatus.valueOf(dto.getStatus()), savedEntity.status);

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findByName(categoryNameVO);
    verify(repository).save(savedEntity);
}
````
---

## 5. Implementation

The implementation includes the following key components:

1. **UI Layer**:
   - `RegisterFigureCategoryUI`: Prompts the user for the category name and status, and calls the controller to create the category.

2. **Application Layer**:
   - `CreateFigureCategoryController`: Validates the uniqueness of the category name and creates the category.

3. **Domain Layer**:
   - `FigureCategory`: Includes a constructor to create a new category and ensures the name is unique.

4. **Persistence Layer**:
   - `JpaFigureCategoryRepository`: Implements the `findByName` and `save` methods to interact with the database.

---

## 6. Integration/Demonstration

To integrate this functionality:
1. Ensure the `RegisterFigureCategoryAction` is registered in the application menu.
2. Verify that the `RegisterFigureCategoryUI` interacts correctly with the controller and repository.
3. Test the end-to-end flow by registering a new figure category in the system.

---

## 7. Observations

- The `FigureCategory` entity ensures that the name is unique and the `createdOn` timestamp is set.
- The `CategoryName` value object validates the name to ensure it is not empty or null.
- The repository implementation (`JpaFigureCategoryRepository`) ensures that the new category is persisted in the database.
