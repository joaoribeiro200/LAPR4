# US 224

## 1. Context

* This task involves developing a feature to allow CRM Collaborators to disable an existing customer representative. Disabling a representative means they are no longer considered active and typically cannot perform certain actions or be assigned to new tasks/customers. This is the first iteration of this disabling functionality.

### 1.1 List of issues

Analysis:

* Identify the entity to be modified: CustomerRepresentative.
* Identify the state change: from ACTIVE to DISABLED.
* Define business rules for disabling: e.g., cannot disable an already disabled representative.
* Understand how to locate a specific representative for disabling.
* Define interaction flow for the user.

Design:

* Design UI for selecting a representative to disable.
* Design Controller to handle the disabling logic, including fetching, validation, and saving.
* Utilize existing CustomerRepresentativeRepository for data access.
* Define a sequence of operations for disabling.

Implement:

* Implement UI and Controller for disabling representatives.
* Ensure the CustomerRepresentative domain entity has a method to change its status to DISABLED.
* Connect to existing data persistence mechanisms.

Test:

* Unit tests for controller logic (e.g., finding representative, validation, state change).
* Unit tests for CustomerRepresentative domain entity disable() method.
* Integration tests for repository interactions (find by ID, save).
* Acceptance tests for UI flow and business rules.

## 2. Requirements

* US 224 Disable a customer representative
* As a CRM Collaborator, I want to disable a customer representative so that they are not contacted in
the future.

**Acceptance Criteria:**

- AC1: The system must allow the CRM Collaborator to select an existing, active customer representative to disable (e.g., by providing their ID after viewing a list of all active representatives).
- AC2: Upon successful disabling, the representative's status must be changed to 'DISABLED'.
- AC3: An attempt to disable a representative who is already 'DISABLED' must be prevented, and an appropriate error message shown.
- AC4: If the specified representative ID does not correspond to an existing representative, an error message must be shown.
- AC5: Upon successful disabling, the system should confirm the action and display key details of the disabled representative (e.g., ID, Name, new Status).
- AC6: Only users with appropriate permissions (e.g., CRM Collaborator) can perform this action.

**Dependencies/References:**

* This US depends on existing functionalities for managing Customer Representatives (i.e., they must exist in the system with a status).

## 3. Analysis

* The core entity for this US is CustomerRepresentative. The functionality involves fetching an instance of this entity and invoking a method that changes its status attribute to DISABLED. The RepresentativeStatus enum defines the possible states.

![US224 - Domain Model](png\domain-model\us224-domain-model.png)

## 4. Design

* The design follows a layered architecture. The UI interacts with a Controller, which retrieves the CustomerRepresentative entity via its Repository, invokes the disable() method on the entity, and then saves the entity back through the Repository. Authorization checks are performed by the controller.

### 4.1. Realization

#### Class Diagram

![a class diagram](png\class-diagram\us224-class-diagram.png "A Class Diagram")

#### System Sequence Diagram (SSD)

![US224 - System Sequence Diagram](png\system-sequence-diagram\us224-ssd.png)

### 4.2. Acceptance Tests

Include here the main tests used to validate the functionality. Focus on how they relate to the acceptance criteria. May be automated or manual tests.

**Test 1:** *Verifies that it is not possible to ...*

**Refers to Acceptance Criteria:** US101.1


```
    @Test
    void testDisableRepresentative_Successful() {

        Long repId = 1L;
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto = mock(CustomerRepresentativeDTO.class);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(representative.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representative.name()).thenReturn("John Doe");
        when(representativeRepo.save(representative)).thenReturn(representative);
        when(representative.toDTO()).thenReturn(dto);

        CustomerRepresentativeDTO result = controller.disableRepresentative(repId);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(representative).disable();
        verify(representativeRepo).save(representative);
        assertEquals(dto, result);
    }

    @Test
    void testDisableRepresentative_NotFound() {

        Long repId = 999L;
        when(representativeRepo.findById(repId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.disableRepresentative(repId));
        assertTrue(ex.getMessage().contains("Customer Representative with ID " + repId + " not found."));
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
    }

    @Test
    void testDisableRepresentative_AlreadyDisabled() {

        Long repId = 5L;
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(representative.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(representative.name()).thenReturn("Jane Doe");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> controller.disableRepresentative(repId));
        assertTrue(ex.getMessage().contains("is already disabled"));
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(representative, never()).disable();
        verify(representativeRepo, never()).save(any());
    }

    @Test
    void testListAllActiveRepresentatives_ReturnsDTOList() {

        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);
        when(representativeRepo.findAllActive()).thenReturn(Arrays.asList(rep1, rep2));

        Iterable<CustomerRepresentativeDTO> result = controller.listAllActiveRepresentatives();

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        assertTrue(result instanceof Iterable);
        assertTrue(((List<?>) result).containsAll(Arrays.asList(dto1, dto2)));
    }
````

## 5. Implementation

The implementation involves:
* com.shodrone.presentation.customer.DisableCustomerRepresentativeUI: Handles user interaction for selecting an active representative and confirming the disable action.
* com.shodrone.presentation.customer.DisableCustomerRepresentativeAction: Entry point for this UI.
* com.shodrone.customermanagement.application.DisableCustomerRepresentativeController: Fetches the CustomerRepresentative, validates if it can be disabled, calls the disable() method on the domain entity, and saves it. Performs authorization checks.
* com.shodrone.customermanagement.domain.CustomerRepresentative: The entity contains the disable() method which changes its status to DISABLED.
* com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository: Used to find representatives by ID, find all active ones for listing, and save changes.

## 6. Integration/Demonstration

To demonstrate this functionality:
1. Ensure the application is running and the database contains:
Several active customer representatives.
At least one representative who is already disabled.
2. Log in as a CRM Collaborator.
3. Navigate to the menu option that triggers the DisableCustomerRepresentativeAction.
4. The UI will list active representatives. Note the ID of an active representative.
5. Enter the ID of the chosen active representative.
6. Verify the success message and that the representative's status is now 'DISABLED'.
7. If listed again (e.g., in a general list or by trying to disable again), they should no longer appear in the "active" list for disabling.

## 7. Observations

* This functionality provides a soft delete mechanism for representatives by changing their status rather than physically removing them from the database. This is generally good practice as it preserves history and allows for potential re-activation in the future.