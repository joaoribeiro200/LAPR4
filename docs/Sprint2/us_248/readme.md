# US 248 - Activate/Deactivate figure categories

## 1. Context

### 1.1 List of issues

**Analysis:**
- Determine how to allow a Show Designer to activate or deactivate a figure category.
- Ensure the system updates the status of the selected category in the database.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports changing the status of a category.

**Implementation:**
- Implement the `ActivateDeactivateFigureCategoryUI`, `ActivateDeactivateFigureCategoryController`, and repository methods.
- Ensure the `FigureCategory` domain class supports status updates.

**Test:**
- Not yet implemented.

---

## 2. Requirements

**US248** - As a Show Designer, I want to activate or deactivate a figure category in the figure category catalogue.

**Acceptance Criteria:**
- The system must allow the user to select a category and change its status to either `ACTIVE` or `INACTIVE`.
- The system must persist the updated status in the database.

**Dependencies/References:**
- US245 - Add figure category - To ensure categories exist to be activated or deactivated.
- US247 - List figure categories - To display the list of categories for selection.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The domain model includes the `FigureCategory` entity, which has the following attributes:
- `id`: Unique identifier for the category.
- `name`: The name of the category, represented as a `CategoryName` value object.
- `status`: The status of the category (`ACTIVE` or `INACTIVE`).
- `createdOn`: Timestamp of when the category was created.
- `lastUpdatedOn`: Timestamp of the last update to the category.

The `FigureCategory` class includes methods `activate()` and `deactivate()` to change the status of a category.

![US248 - Domain Model](png/domain-model/us248-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                        | Answer                                       |
|----------------|-----------------------------------------------------------------|----------------------------------------------|
| Step 1         | ...interacting with the user?                                   | `ActivateDeactivateFigureCategoryUI`         |
|                | ...activating the UI?                                           | `ActivateDeactivateFigureCategoryAction`     |
| Step 2         | ...coordinating the user story?                                 | `ActivateDeactivateFigureCategoryController` |
| Step 3         | ...retrieving and updating the Figure Category in the database? | `JpaFigureCategoryRepository`                |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US248 - System Sequence Diagram](png/system-sequence-diagram/us248-ssd.png)

#### Class Diagram

The class diagram includes the following key classes:
- `ActivateDeactivateFigureCategoryUI`: Handles user interaction.
- `ActivateDeactivateFigureCategoryController`: Coordinates the activation/deactivation process.
- `FigureCategoryRepository`: Provides access to the database.
- `FigureCategory`: Represents the domain entity.

![US248 - Class Diagram](png/class-diagram/us248-class-diagram.png)

### 4.2. Acceptance Tests


**Verifies unauthorized user cannot list categories**

```java
@Test
void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
    doThrow(UnauthorizedException.class).when(authz)
            .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    assertThrows(UnauthorizedException.class, () -> {
        victim.listAllCategories();
    });

    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verifyNoInteractions(repository);
}
````
**Verifies empty list is returned when no categories exist**

````java
@Test
void shouldReturnEmptyListWhenNoCategoriesExist() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    when(repository.findAll()).thenReturn(List.of());

    List<FigureCategoryDTO> result = victim.listAllCategories();

    assertTrue(result.isEmpty());
    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findAll();
}
````
**Verifies successful retrieval of categories**

````java
@Test
void shouldReturnListOfCategories() {
    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

    FigureCategory category1 = mock(FigureCategory.class);
    FigureCategory category2 = mock(FigureCategory.class);
    when(category1.toDTO()).thenReturn(new FigureCategoryDTO("1L", "Category 1", "ACTIVE", null, null));
    when(category2.toDTO()).thenReturn(new FigureCategoryDTO("2L", "Category 2", "INACTIVE", null, null));
    when(repository.findAll()).thenReturn(List.of(category1, category2));

    List<FigureCategoryDTO> result = victim.listAllCategories();

    assertEquals(2, result.size());
    assertEquals("Category 1", result.get(0).getName());
    assertEquals("Category 2", result.get(1).getName());
    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findAll();
}
````
**Verifies successful activation of category figure**
````java
@Test
    void shouldActivateCategorySuccessfully() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        victim.changeCategoryStatus(1L, "ACTIVE");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
        verify(category).activate();
        verify(repository).save(category);
    }
````
**Verifies successful deactivation of category figure**
````java
@Test
    void shouldDeactivateCategorySuccessfully() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        victim.changeCategoryStatus(1L, "INACTIVE");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
        verify(category).deactivate();
        verify(repository).save(category);
    }
````

---

## 5. Implementation

The implementation includes the following key components:

1. **UI Layer**:
   - `ActivateDeactivateFigureCategoryUI`: Displays the list of categories, allows the user to select one, and change its status.

2. **Application Layer**:
   - `ActivateDeactivateFigureCategoryController`: Retrieves the selected category, updates its status, and saves it.

3. **Domain Layer**:
   - `FigureCategory`: Includes methods `activate()` and `deactivate()` to change the status of a category.

4. **Persistence Layer**:
   - `JpaFigureCategoryRepository`: Implements the `findById` and `save` methods to retrieve and update categories in the database.

---

## 6. Integration/Demonstration

To integrate this functionality:
1. Ensure the `ActivateDeactivateFigureCategoryAction` is registered in the application menu.
2. Verify that the `ActivateDeactivateFigureCategoryUI` interacts correctly with the controller and repository.
3. Test the end-to-end flow by activating and deactivating figure categories in the system.

---

## 7. Observations

- The `FigureCategory` entity ensures that the status is updated correctly and the `lastUpdatedOn` timestamp is set.
- The repository implementation (`JpaFigureCategoryRepository`) ensures that the updated category is persisted in the database.
- The `ActivateDeactivateFigureCategoryUI` provides a clear and user-friendly interface for changing the status of categories.