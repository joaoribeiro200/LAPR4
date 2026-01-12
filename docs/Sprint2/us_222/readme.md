# US 222

## 1. Context

* This task involves developing a feature to allow CRM Collaborators to view a list of active customer representatives associated with a specific customer. This enhances visibility into customer relationship management. This is the first iteration of this specific listing functionality.

### 1.1 List of issues

Analysis:

* Identify entities involved: Customer, CustomerRepresentative.
* Identify key attributes for filtering and display: VATNumber (for customer selection), RepresentativeStatus (for filtering active representatives).
* Understand how to access a customer's representatives.
* Define interaction flow for the user to select a customer and view their representatives.

Design:

* Design UI for customer selection and display of representatives.
* Design Controller to handle the logic of fetching and filtering data.
* Use existing Repository interfaces for data access.
* Use existing DTOs for data transfer to the UI.
* Define a sequence of operations for listing.

Implement:

* Implement UI and Controller for listing representatives.
* Ensure domain classes (Customer) can provide lists of representatives.
* Connect to existing data persistence mechanisms.

Test:

* Unit tests for controller logic (e.g., fetching customer, filtering representatives).
* Integration tests for repository interactions.
* Acceptance tests for UI flow and correct display of information.

## 2. Requirements

* US 222 List customer representatives
* As a CRM Collaborator, I want to list all customer representatives of a given customer. It should not list
disabled representatives.

**Acceptance Criteria:**

- AC1: The system must allow the CRM Collaborator to select an existing customer (e.g., by providing their VAT number after viewing a list of all customers).
- AC2: Upon selecting a customer, the system must display a list of all their active customer representatives.
- AC3: The displayed list for each representative should include at least: ID, Name, Email, Phone Number, and Position.
- AC4: Disabled representatives for the selected customer must not be included in the list.
- AC5: If the selected customer has no active representatives, an appropriate informative message should be displayed.
- AC6: If the specified customer VAT number does not correspond to an existing customer, an error message must be shown.

**Dependencies/References:**

* This US depends on existing functionalities for managing Customers and Customer Representatives (i.e., they must exist in the system and representatives must have a status).
* Relies on the Customer entity's ability to provide its associated representatives.

## 3. Analysis

* To support this functionality, the existing Domain Model is largely sufficient. The key aspects are the Customer entity, its association with CustomerRepresentative entities, and the RepresentativeStatus enum which allows filtering for ACTIVE representatives.
* The Customer entity needs a mechanism to provide a collection of its representatives, filtered by their status.

![US222 - Domain Model](png\domain-model\us222-domain-model.png)

## 4. Design

* The design follows a layered architecture. The UI interacts with a Controller, which retrieves data via Repositories. The Customer domain entity itself will be responsible for providing its list of active representatives.

### 4.1. Realization

#### Class Diagram

![a class diagram](png\class-diagram\us222-class-diagram.png "A Class Diagram")

#### System Sequence Diagram (SSD)

![US222 - System Sequence Diagram](png\system-sequence-diagram\us222-ssd.png)

### 4.2. Acceptance Tests

Include here the main tests used to validate the functionality. Focus on how they relate to the acceptance criteria. May be automated or manual tests.

**Test 1:** *Verifies that it is not possible to ...*

**Refers to Acceptance Criteria:** US101.1


```
@Test
    void testListActiveRepresentativesByVat_ReturnsDTOList() {

        String vatStr = "123456789";
        VATNumber vat = VATNumber.valueOf(vatStr);
        Customer customer = mock(Customer.class);

        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);

        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(customerRepo.ofIdentity(vat)).thenReturn(Optional.of(customer));
        when(customer.findRepresentativesByStatus(RepresentativeStatus.ACTIVE))
                .thenReturn(Arrays.asList(rep1, rep2));
        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);

        List<CustomerRepresentativeDTO> result = controller.listActiveRepresentativesByVat(vatStr);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
        assertEquals(2, result.size());
        assertTrue(result.contains(dto1));
        assertTrue(result.contains(dto2));
    }

    @Test
    void testListActiveRepresentativesByVat_CustomerNotFound() {

        String vatStr = "000000000";
        VATNumber vat = VATNumber.valueOf(vatStr);
        when(customerRepo.ofIdentity(vat)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.listActiveRepresentativesByVat(vatStr));
        assertEquals("Customer with VAT Number " + vat + " not found", ex.getMessage());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
    }

    @Test
    void testAllCustomers_ReturnsIterable() {

        Iterable<Customer> customers = mock(Iterable.class);
        when(customerRepo.findAll()).thenReturn(customers);

        Iterable<Customer> result = controller.allCustomers();

        assertEquals(customers, result);
    }
````

## 5. Implementation

The implementation focuses on:
* com.shodrone.presentation.customer.ListCustomerRepresentativesUI: Manages user interaction for selecting a customer and displaying the list of their active representatives.
* com.shodrone.presentation.customer.ListCustomerRepresentativesAction: Serves as the entry point for this functionality.
* com.shodrone.customermanagement.application.ListCustomerRepresentativesController: Fetches the customer, invokes the domain logic on the customer object to get active representatives, and prepares DTOs for the UI.
* com.shodrone.customermanagement.domain.Customer: The Customer entity now includes a method like findRepresentativesByStatus(RepresentativeStatus status) which filters its collection of CustomerRepresentative objects based on the provided status.
* Relevant repository methods (CustomerRepository.ofIdentity(), CustomerRepository.findAll()) are utilized.

## 6. Integration/Demonstration

To demonstrate this functionality:
1. Ensure the application is running and the database contains: Several customers. At least one customer with multiple active representatives. At least one customer with only disabled representatives or no representatives. At least one customer with a mix of active and disabled representatives.
2. Log in as a CRM Collaborator.
3. Navigate to the menu option that triggers the ListCustomerRepresentativesAction.
4. The UI will list available customers. Enter the VAT of a customer from step 1.
5. Observe the output: For the customer with multiple active reps, verify all active reps are listed with correct details, and no disabled reps are shown. For the customer with no active reps, verify the appropriate message is shown. Try entering a non-existent VAT and verify the error message.

## 7. Observations

* The current display format in the UI is fixed. Future enhancements could include sorting or additional filtering options for the listed representatives.