# US 246 - Edit figure category

## 1. Context

### 1.1 List of issues

**Analysis:**
- Determine how to allow a Show Designer to edit an existing figure category.
- Ensure the system validates the existence of the category before editing.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports updating the category name.

**Implementation:**
- Implement the `EditFigureCategoryUI`, `EditFigureCategoryController`, and repository methods.
- Ensure the `FigureCategory` domain class supports name updates.

**Test:**
- Unit tests for the `EditFigureCategoryController`
---

## 2. Requirements

**US246** - As a Show Designer, I want to edit an existing figure category in the figure category catalogue.

**Acceptance Criteria:**
- The system must validate the existence of the figure category before allowing edits.
- The system must persist the updated figure category in the database.

**Dependencies/References:**
- None.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The domain model includes the `FigureCategory` entity, which has the following attributes:
- `id`: Unique identifier for the category.
- `name`: The name of the category, represented as a `CategoryName` value object.
- `status`: The status of the category (`ACTIVE` or `INACTIVE`).

The `FigureCategory` class includes a method `updateName(CategoryName newName)` to update the category name.

![US246 - Domain Model](png/domain-model/us246-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?            | Answer                         |
|----------------|-----------------------------------------------------|--------------------------------|
| Step 1         | ...interacting with the user?                       | `EditFigureCategoryUI`         |
|                | ...activating the UI?                               | `EditFigureCategoryAction`     |
| Step 2         | ...coordinating the user story?                     | `EditFigureCategoryController` |
|                | ...editing the Figure Category?                     | `EditFigureCategoryController` |
| Step 3         | ...persisting the Figure Category in the database?  | `JpaFigureCategoryRepository`  |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US246 - System Sequence Diagram](png/system-sequence-diagram/us246-ssd.png)

#### Class Diagram

The class diagram includes the following key classes:
- `EditFigureCategoryUI`: Handles user interaction.
- `EditFigureCategoryController`: Coordinates the editing process.
- `FigureCategoryRepository`: Provides access to the database.
- `FigureCategory`: Represents the domain entity.

![US246 - Class Diagram](png/class-diagram/us246-class-diagram.png)

### 4.2. Acceptance Tests

**Verifies unauthorized user cannot edit a category**

````java
@Test
void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
    doThrow(UnauthorizedException.class).when(authz)
            .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    FigureCategoryDTO dto = mock(FigureCategoryDTO.class);
    when(dto.getId()).thenReturn("1");
    when(dto.getName()).thenReturn("Test Name");

    assertThrows(UnauthorizedException.class, () -> {
        victim.editFigureCategoryName(Long.valueOf(dto.getId()), dto.getName());
    });

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
}
````

**Verifies exception is thrown when category is not found**

````java
@Test
void shouldThrowIllegalArgumentExceptionWhenCategoryNotFound() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    Long invalidId = 1L;
    when(repository.findById(invalidId)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> {
        victim.editFigureCategoryName(invalidId, "New Name");
    });

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findById(invalidId);
}
````

**Verifies successful editing of a valid category**

````java
@Test
void shouldSuccessfullyEditFigureCategoryName() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    Long validId = 1L;
    FigureCategory category = mock(FigureCategory.class);
    when(repository.findById(validId)).thenReturn(Optional.of(category));

    String newName = "Updated Name";
    doNothing().when(category).updateName(new CategoryName(newName));
    when(repository.save(category)).thenReturn(category);

    victim.editFigureCategoryName(validId, newName);

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findById(validId);
    verify(category).updateName(new CategoryName(newName));
    verify(repository).save(category);
}
````
---

## 5. Implementation

The implementation includes the following key components:

1. **UI Layer**:
    - `EditFigureCategoryUI`: Prompts the user for the category ID and new name, and calls the controller to update the category.

2. **Application Layer**:
    - `EditFigureCategoryController`: Fetches the category from the repository, validates its existence, and updates its name.

3. **Domain Layer**:
    - `FigureCategory`: Includes the `updateName` method to update the category name.

4. **Persistence Layer**:
    - `JpaFigureCategoryRepository`: Implements the `findById` and `save` methods to interact with the database.

---

## 6. Integration/Demonstration

To integrate this functionality:
1. Ensure the `EditFigureCategoryAction` is registered in the application menu.
2. Verify that the `EditFigureCategoryUI` interacts correctly with the controller and repository.
3. Test the end-to-end flow by editing a figure category in the system.

---

## 7. Observations

- The `FigureCategory` entity ensures that the name is updated correctly and the `lastUpdatedOn` timestamp is refreshed.
- The `CategoryName` value object validates the new name to ensure it is not empty or null.
- The repository implementation (`JpaFigureCategoryRepository`) ensures that the updated category is persisted in the database.