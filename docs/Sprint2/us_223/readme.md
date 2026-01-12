# US 223

## 1. Context

* This task involves developing a feature to allow CRM Collaborators to update the contact information (specifically email and phone number) of an existing customer representative. This is crucial for maintaining accurate contact details. This is the first iteration of this editing functionality.

### 1.1 List of issues

Analysis:

* Identify the entity to be modified: CustomerRepresentative.
* Identify attributes that can be edited: email, phoneNumber.
* Define business rules for editing: e.g., only active representatives can be edited.
* Understand how to locate a specific representative for editing.
* Define interaction flow for the user.

Design:

* Design UI for selecting a representative and inputting new contact details.
* Design Controller to handle the update logic, including fetching, validation, and saving.
* Utilize existing CustomerRepresentativeRepository for data access.
* Define a sequence of operations for updating.

Implement:

* Implement UI and Controller for editing representative details.
* Ensure the CustomerRepresentative domain entity has methods to update its contact information.
* Connect to existing data persistence mechanisms.

Test:

* Unit tests for controller logic (e.g., finding representative, validation, updating fields).
* Unit tests for CustomerRepresentative domain entity update methods.
* Integration tests for repository interactions (find by ID, save).
* Acceptance tests for UI flow and business rules.

## 2. Requirements

* US 223 Edit a customer representative
* As a CRM Collaborator, I want to edit the information (email and phone number) of a customer
representative. All other information cannot be changed.

**Acceptance Criteria:**

- AC1: The system must allow the CRM Collaborator to select an existing customer representative to edit (e.g., by providing their ID after viewing a list of all active representatives).
- AC2: The system must allow updating the representative's email address.
- AC3: The system must allow updating the representative's phone number.
- AC4: If new values are provided for email and/or phone number, these should be updated for the selected representative.
- AC5: If the user leaves a field (email or phone) blank during editing, that specific field should not be updated for the representative.
- AC6: An attempt to edit a representative who is not 'ACTIVE' (e.g., 'DISABLED') must be prevented, and an appropriate error message shown.
- AC7: If no new information (neither email nor phone) is provided for update, the system should inform the user, and no update should occur.
- AC8: If the specified representative ID does not correspond to an existing representative, an error message must be shown.
- AC9: Upon successful update, the system should confirm the action.

**Dependencies/References:**

* This US depends on existing functionalities for managing Customer Representatives (i.e., they must exist in the system with a status and contact details).

## 3. Analysis

* The core entity for this US is CustomerRepresentative. The functionality involves fetching an instance of this entity, allowing modification of its Email and PhoneNumber value objects, and persisting these changes. The RepresentativeStatus is also key, as it dictates whether a representative can be edited.

![US223 - Domain Model](png\domain-model\us223-domain-model.png)

## 4. Design

* The design follows a layered architecture. The UI interacts with a Controller, which retrieves the CustomerRepresentative entity via its Repository, invokes update methods on the entity, and then saves the entity back through the Repository.

### 4.1. Realization

#### Class Diagram

![a class diagram](png\class-diagram\us223-class-diagram.png "A Class Diagram")

#### System Sequence Diagram (SSD)

![US223 - System Sequence Diagram](png\system-sequence-diagram\us223-ssd.png)

### 4.2. Acceptance Tests

Include here the main tests used to validate the functionality. Focus on how they relate to the acceptance criteria. May be automated or manual tests.

**Test 1:** *Verifies that it is not possible to ...*

**Refers to Acceptance Criteria:** US101.1


```
    @Test
    void testUpdateContactInfo_EmailAndPhoneUpdatedSuccessfully() {
        Long repId = 1L;
        String newEmail = "new@example.com";
        String newPhone = "123456789";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, newEmail, newPhone);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        verify(rep).updateEmail(any());
        verify(rep).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_OnlyEmailUpdated() {
        Long repId = 2L;
        String newEmail = "onlyemail@example.com";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, newEmail, null);

        verify(rep).updateEmail(any());
        verify(rep, never()).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_OnlyPhoneUpdated() {
        Long repId = 3L;
        String newPhone = "987654321";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, "", newPhone);

        verify(rep, never()).updateEmail(any());
        verify(rep).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_NoValidFieldsProvided() {
        Long repId = 4L;

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.updateContactInfo(repId, "   ", null));
        assertEquals("No valid fields provided for update.", ex.getMessage());

        verify(representativeRepo, never()).save(any());
    }

    @Test
    void testUpdateContactInfo_RepresentativeNotFound() {
        Long repId = 99L;
        when(representativeRepo.findById(repId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.updateContactInfo(repId, "a@b.com", "123"));
        assertEquals("Customer Representative not found", ex.getMessage());
    }

    @Test
    void testUpdateContactInfo_RepresentativeDisabled() {
        Long repId = 5L;
        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.updateContactInfo(repId, "a@b.com", "123"));
        assertEquals("Customer Representative is not active.", ex.getMessage());
    }

    @Test
    void testGetAllRepresentatives_ReturnsIterable() {
        Iterable<CustomerRepresentative> expected = mock(Iterable.class);
        when(representativeRepo.findAllActive()).thenReturn(expected);

        Iterable<CustomerRepresentative> result = controller.getAllRepresentatives();

        assertEquals(expected, result);
    }
````

## 5. Implementation

The implementation involves:
* com.shodrone.presentation.customer.EditCustomerRepresentativeUI: Handles user interaction for selecting a representative and inputting new email and/or phone number.
* com.shodrone.presentation.customer.EditCustomerRepresentativeAction: Entry point for this UI.
* com.shodrone.customermanagement.application.EditCustomerRepresentativeController: Fetches the CustomerRepresentative, validates editability (e.g., status), creates new Email or PhoneNumber Value Objects if data is provided, calls update methods on the domain entity, and saves it.
* com.shodrone.customermanagement.domain.CustomerRepresentative: The entity contains updateEmail(Email) and updatePhoneNumber(PhoneNumber) methods to change its state.
* com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository: Used to find representatives by ID, find all active ones for listing, and save changes.

## 6. Integration/Demonstration

To demonstrate this functionality:
1. Ensure the application is running and the database contains: Several active customer representatives with existing email and phone numbers.
2. Log in as a CRM Collaborator.
3. Navigate to the menu option that triggers the EditCustomerRepresentativeAction.
4. The UI will list active representatives. Note the ID of an active representative.
5. Enter the ID of the chosen active representative.
6. Enter a new email address. Leave the phone number blank. Submit.
7. Verify the success message.
8. (Optional) Check the database or list representatives again to see the updated email and unchanged phone.
9. Edit the same representative again. Leave the email blank. Enter a new phone number. Submit.
10. Verify the success message.
* Note: You can edit both email and phone number at the same time.

## 7. Observations

* The current implementation correctly handles partial updates (only email, only phone, or both). It also enforces the business rule of only allowing edits on active representatives. The use of Value Objects for Email and PhoneNumber can be extended to include more complex validation within those VOs if needed in the future (e.g., specific email formats, phone number patterns).