# US 247 - List figure categories

## 1. Context

### 1.1 List of issues

**Analysis:**
- Determine how to allow a Show Designer to view all figure categories.
- Ensure the system retrieves both active and inactive categories.

**Design:**
- Define the interaction between the UI, controller, and repository.
- Ensure the domain model supports listing categories with their details.

**Implementation:**
- Implement the `ListFigureCategoriesUI`, `ListFigureCategoryController`, and repository methods.
- Ensure the `FigureCategory` domain class supports conversion to DTO for display purposes.

**Test:**
- - Unit tests for `ListFigureCategoryController`.

---

## 2. Requirements

**US247** - As a Show Designer, I want to list all figure categories in the figure category catalogue.

**Acceptance Criteria:**
- The system must retrieve all figure categories, including both active and inactive ones.
- The system must display the details of each category, including ID, name, status, and timestamps.

**Dependencies/References:**
- US245 - Add figure category - To ensure categories exist to be listed.
- US246 - Edit figure category - To verify changes made to categories.
- US248 - Deactivate/Activate figure categories - To reflect the current status of categories.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The domain model includes the `FigureCategory` entity, which has the following attributes:
- `id`: Unique identifier for the category.
- `name`: The name of the category, represented as a `CategoryName` value object.
- `status`: The status of the category (`ACTIVE` or `INACTIVE`).
- `createdOn`: Timestamp of when the category was created.
- `lastUpdatedOn`: Timestamp of the last update to the category.

The `FigureCategory` class includes a method `toDTO()` to convert the entity into a `FigureCategoryDTO` for display purposes.

![US247 - Domain Model](png/domain-model/us247-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?               | Answer                         |
|----------------|--------------------------------------------------------|--------------------------------|
| Step 1         | ...interacting with the user?                          | `ListFigureCategoriesUI`       |
|                | ...activating the UI?                                  | `ListFigureCategoriesAction`   |
| Step 2         | ...coordinating the user story?                        | `ListFigureCategoryController` |
| Step 3         | ...retrieving the Figure Categories from the database? | `JpaFigureCategoryRepository`  |

### 4.1. Realization

#### System Sequence Diagram (SSD)

![US247 - System Sequence Diagram](png/system-sequence-diagram/us247-ssd.png)

#### Class Diagram

The class diagram includes the following key classes:
- `ListFigureCategoriesUI`: Handles user interaction.
- `ListFigureCategoryController`: Coordinates the listing process.
- `FigureCategoryRepository`: Provides access to the database.
- `FigureCategory`: Represents the domain entity.

![US247 - Class Diagram](png/class-diagram/us247-class-diagram.png)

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
    when(repository.findAll()).thenReturn(Arrays.asList(category1, category2));

    List<FigureCategoryDTO> result = victim.listAllCategories();

    assertEquals(2, result.size());
    assertEquals("Category 1", result.get(0).getName());
    assertEquals("Category 2", result.get(1).getName());
    verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    verify(repository).findAll();
}


````
---

## 5. Implementation

The implementation includes the following key components:

1. **UI Layer**:
    - `ListFigureCategoriesUI`: Displays the list of figure categories to the user.

2. **Application Layer**:
    - `ListFigureCategoryController`: Retrieves all categories from the repository and converts them to DTOs.

3. **Domain Layer**:
    - `FigureCategory`: Includes the `toDTO` method to convert the entity into a `FigureCategoryDTO`.

4. **Persistence Layer**:
    - `JpaFigureCategoryRepository`: Implements the `findAll` and `findAllActive` methods to retrieve categories from the database.

---

## 6. Integration/Demonstration

To integrate this functionality:
1. Ensure the `ListFigureCategoriesAction` is registered in the application menu.
2. Verify that the `ListFigureCategoriesUI` interacts correctly with the controller and repository.
3. Test the end-to-end flow by listing all figure categories in the system.

---

## 7. Observations

- The `FigureCategory` entity ensures that all relevant details are included in the `FigureCategoryDTO`.
- The repository implementation (`JpaFigureCategoryRepository`) ensures that both active and inactive categories can be retrieved.
- The `ListFigureCategoriesUI` provides a clear and user-friendly display of the categories.