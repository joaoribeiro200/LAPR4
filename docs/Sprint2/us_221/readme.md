# US 221

## 1. Context

* This task involves developing a new feature to allow CRM Collaborators to manage customer relationships by assigning specific representatives to customers. This is the first iteration of this functionality.


### 1.1 List of issues

Analysis:

* Identify entities involved: Customer, CustomerRepresentative.
* Identify value objects: VATNumber, Email, PhoneNumber.
* Define states for CustomerRepresentative: Active, Disabled.
* Understand the relationship cardinality between Customer and CustomerRepresentative.
* Define interaction flow for the user.

Design:

* Design UI for selecting customer and representative.
* Design Controller to handle the business logic.
* Design Repository interfaces for data access.
* Design DTOs for data transfer.
* Define a sequence of operations for the assignment.

Implement:

* Implement UI, Controller, Repositories, Domain classes, DTOs.
* Implement business rules for assignment (e.g., representative status, existing assignments).

Test:

* Unit tests for controller logic and domain entities.
* Integration tests for repository interactions.
* Acceptance tests for UI flow and business rules.

## 2. Requirements

*US 221 Add a customer representative*
* As a CRM Collaborator, I want to register a new representative of a customer.
* The customer representative will also be a user of the system (restricted to the Customer App), thus
each representative will be a distinct system user. There is no need to verify that customer
representative’s email in the customer’s domain. Actually, this could be extremely challenging or even
impossible, and many users have emails outside the company’s domain

**Acceptance Criteria:**

- AC1: The system must allow selecting an existing customer by their VAT number from a displayed list of all customers.
- AC2: The system must allow selecting an existing, 'ACTIVE', and currently unassigned customer representative by their ID from a displayed list of such representatives.
- AC3: An 'ACTIVE' representative who is already assigned to a different customer cannot be assigned to a new customer. An appropriate error message must be shown.
- AC4: An 'ACTIVE' representative who is already assigned to the same target customer cannot be re-assigned. An appropriate message should inform the user.
- AC5: A representative whose status is not 'ACTIVE' (e.g., 'DISABLED') cannot be assigned. An appropriate error message must be shown.
- AC6: Upon successful assignment, the system should confirm the action and display key details of the assigned representative and the customer (e.g., Representative Name, Representative ID, Customer VAT).
- AC7: If the specified customer VAT number does not correspond to an existing customer, an error message must be shown.
- AC8: If the specified representative ID does not correspond to an existing representative, an error message must be shown.

**Dependencies/References:**

* This US depends on existing functionalities for managing Customers (e.g., Customer creation) and Customer Representatives (e.g., Representative registration, which defines their initial status and details).
* It relies on the SystemUser entity for linking representatives to system accounts and AuthorizationService for role checks.

## 3. Analysis

To understand the core components and their relationships for this functionality, a Domain Model was developed. It highlights the main entities (Customer, CustomerRepresentative), their attributes, important value objects (VATNumber, Email, PhoneNumber), and the states a CustomerRepresentative can be in (RepresentativeStatus). 

The key relationships are:
 * A Customer can have multiple CustomerRepresentatives assigned to them over time, but for this specific US, we are focused on a direct assignment link. The model Customer "1" -- "0..*" CustomerRepresentative : has > implies that a customer can be associated with zero or more representatives. In the context of CustomerRepresentative, it will have a reference to at most one Customer it is currently assigned to.
 * A CustomerRepresentative has a specific RepresentativeStatus, an Email, and a PhoneNumber.
 * Each CustomerRepresentative is also linked to a SystemUser.

![US221 - Domain Model](png\domain-model\us221-domain-model.png)

## 4. Design

* The design follows a layered architecture approach: Presentation (UI), Application (Controller), Domain (Entities, Value Objects, Repositories), and Infrastructure (Persistence).

### 4.1. Realization

#### Class Diagram
![a class diagram](png\class-diagram\us221-class-diagram.png "A Class Diagram")

#### System Sequence Diagram (SSD)

![US221 - System Sequence Diagram](png\system-sequence-diagram\us221-ssd.png)

### 4.2. Acceptance Tests

Include here the main tests used to validate the functionality. Focus on how they relate to the acceptance criteria. May be automated or manual tests.

**Test 1:** *Verifies that it is not possible to ...*

**Refers to Acceptance Criteria:** US101.1


```
@Test
    void testAssignRepresentativeToCustomer_Success() {
        Long repId = 1L;
        String vatStr = "PT123456789";

        VATNumber vat = VATNumber.valueOf(vatStr);
        Customer customer = mock(Customer.class);
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto = mock(CustomerRepresentativeDTO.class);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(customerRepo.findByVATNumber(vat)).thenReturn(Optional.of(customer));
        when(representative.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representative.customer()).thenReturn(null);
        when(representative.toDTO()).thenReturn(dto);
        when(representativeRepo.save(representative)).thenReturn(representative);

        CustomerRepresentativeDTO result = controller.assignRepresentativeToCustomer(repId, vatStr);

        assertEquals(dto, result);
        verify(representative).assignToCustomer(customer);
        verify(representativeRepo).save(representative);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
    }

    @Test
    void testAssignRepresentativeToCustomer_RepNotFound() {
        when(representativeRepo.findById(anyLong())).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                controller.assignRepresentativeToCustomer(99L, "PT999999999"));
        assertTrue(ex.getMessage().contains("Representative with ID 99 not found."));
    }

    @Test
    void testAssignRepresentativeToCustomer_CustomerNotFound() {
        Long repId = 2L;
        String vatStr = "PT000000000";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("Customer with VAT PT000000000 not found."));
    }

    @Test
    void testAssignRepresentativeToCustomer_RepNotActive() {
        Long repId = 3L;
        String vatStr = "PT111111111";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        Customer customer = mock(Customer.class);

        when(rep.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(rep.name()).thenReturn("Maria Silva");
        when(rep.identity()).thenReturn(repId);
        when(rep.customer()).thenReturn(null);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customer));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("is not active and cannot be assigned"));
    }

    @Test
    void testAssignRepresentativeToCustomer_AlreadyAssignedToSameCustomer() {
        Long repId = 4L;
        String vatStr = "PT222222222";

        Customer customer = mock(Customer.class);
        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(rep.customer()).thenReturn(customer);
        when(customer.vatNumber()).thenReturn(VATNumber.valueOf(vatStr));
        when(rep.name()).thenReturn("João Silva");
        when(rep.identity()).thenReturn(repId);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customer));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("already assigned to this customer"));
    }

    @Test
    void testAssignRepresentativeToCustomer_AlreadyAssignedToOtherCustomer() {
        Long repId = 5L;
        String vatStr = "PT333333333";

        Customer customerA = mock(Customer.class);
        Customer customerB = mock(Customer.class);
        when(customerA.vatNumber()).thenReturn(VATNumber.valueOf("PT000000000"));
        when(customerB.vatNumber()).thenReturn(VATNumber.valueOf(vatStr));

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(rep.customer()).thenReturn(customerA);
        when(rep.name()).thenReturn("Carlos Santos");
        when(rep.identity()).thenReturn(repId);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customerB));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("already assigned to another customer"));
    }

    @Test
    void testListUnassignedActiveRepresentatives() {
        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);
        when(representativeRepo.findUnassignedRepresentatives()).thenReturn(List.of(rep1, rep2));

        Iterable<CustomerRepresentativeDTO> result = controller.listUnassignedActiveRepresentatives();

        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR);
    }
````

## 5. Implementation

The implementation follows the design specified. Key classes include:
* com.shodrone.presentation.customer.AddCustomerRepresentativeUI: Handles user interaction, data input, and display.
* com.shodrone.presentation.customer.AddCustomerRepresentativeAction: Entry point for the UI from a menu system.
* com.shodrone.customermanagement.application.AddCustomerRepresentativeController: Orchestrates the use case, validates inputs, interacts with repositories, and enforces business rules.
* com.shodrone.customermanagement.domain.CustomerRepresentative: Domain entity representing the representative, contains logic for assignment and status changes.
* com.shodrone.customermanagement.domain.Customer: Domain entity for customers.
* com.shodrone.customermanagement.repositories.CustomerRepository: Interface for customer data access.
* com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository: Interface for representative data access.
* JPA implementations of these repositories will be used for persistence.

## 6. Integration/Demonstration

To demonstrate this functionality:
1. Ensure the application is running and the database is populated with some customers and customer representatives (some active and unassigned, some active and assigned, some disabled).
2. Log in as a CRM Collaborator.
3. Navigate to the menu option that triggers the AddCustomerRepresentativeAction.
4. The UI will prompt for the customer's VAT. Enter a valid VAT.
5. The UI will then list available (active, unassigned) representatives. Enter the ID of a representative.
6. The system will attempt the assignment and display a success or error message.
7. Verify in the database or through another system views that the assignment has been correctly made or rejected according to the business rules.

## 7. Observations

* The current design assumes that a representative can only be assigned to one customer at a time. If a representative could be assigned to multiple customers, the domain model and business logic for assignToCustomer would need to be revisited (e.g., a many-to-many relationship between Customer and Representative, potentially with a join table/entity representing the assignment itself).
* The listing of representatives in the UI currently fetches all unassigned active representatives. For systems with a very large number of representatives, pagination or more advanced search/filtering capabilities might be necessary in the future.