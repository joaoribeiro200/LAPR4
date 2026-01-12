# US220 – Register Customer

## 1. Context

### 1.1 Overview

A CRM employee wants to register a customer (a legal entity) in the system so that the system automatically creates a representative for the customer, who will also be a system user (Customer App). This process can be triggered either via the user interface or through bootstrap.

---

## 2. Requirements

**US220** – As a CRM employee, I want to register a customer so that the system automatically creates the customer’s representative, who will also be a user of the system (Customer App). It should also be possible to do this via bootstrap.

### Acceptance Criteria

- The customer has a unique fiscal identification number (VAT Number) with 9 digits.
- The customer’s name and address must be provided.
- The customer representative must have a username, full name, email, phone number, password, and role.
- The system creates a `SystemUser` for the representative with the `REPRESENTATIVE` role.
- Both the customer and the representative must be persisted.
- VAT Number and username duplication must be prevented.

---

## 3. Analysis

### 3.1 Entities and Value Objects Involved

| Entity / VO                 | Description                                                                                  |
|----------------------------|----------------------------------------------------------------------------------------------|
| **Customer**                | Represents the registered legal entity customer.                                            |
| **CustomerRepresentative** | Representative linked to the customer, also a system user.                                  |
| **SystemUser**              | System user created for the representative with role `REPRESENTATIVE`.                      |
| **VATNumber**               | Value Object representing the customer’s fiscal number; unique and validated.               |
| **Address**                 | Value Object encapsulating the customer’s address; immutable and validated for non-empty.  |
| **Email**                   | Value Object encapsulating the representative’s email; validated and immutable.             |
| **PhoneNumber**             | Value Object encapsulating the representative’s phone number; validated for non-empty.      |
| **RegisterCustomerController** | Application controller handling the registration flow.                                     |
| **RegisterCustomerUseCase** | Use case containing the main business logic for registration.                               |
| **RegisterCustomerDTO**     | DTO transporting UI data to the controller.                                                 |

---

## 4. Design

### 4.1 Value Objects – Technical Details

- **VATNumber**
    - Immutable and unique.
    - Validated at creation (`valueOf`) to be non-null and non-empty.
    - Used as the primary identity of the customer.

- **Address**
    - Immutable.
    - Encapsulates the address as a single string (future extension possible).
    - Constructor validation prevents null or empty values.

- **Email**
    - Extends the `EmailAddress` class from the eapli framework, which performs format validation.
    - Immutable and embeddable.

- **PhoneNumber**
    - Immutable.
    - Validates the phone number is not null or empty.
    - Can be extended for specific format validation.

### 4.2 Questions and Answers

| Step | Question                                | Answer                                                        |
|-------|----------------------------------------|---------------------------------------------------------------|
| Q1    | Who initiates the registration?         | CRM Employee via `RegisterCustomerUI`.                        |
| Q2    | Who performs data validation?           | `RegisterCustomerController`.                                 |
| Q3    | How is VAT uniqueness ensured?           | Repository lookup via the controller.                         |
| Q4    | How is the representative user created? | Via a factory method creating a `SystemUser`.                 |
| Q5    | How is the customer persisted?           | Via the domain repository.                                    |

### 4.3 System Sequence Diagram (SSD)

![US220 - System Sequence Diagram](png/system-sequence-diagram/us220-ssd.png)

### 4.4 Class Diagram

![US220 - Class Diagram](png/class-diagram/us220-class-diagram.png)

---

## 5. Implementation

### 5.1 Registration Flow

1. The UI collects customer and representative data, performing basic field validation.
2. The DTO is passed to the `RegisterCustomerController`.
3. The controller performs business validations:
    - Checks VATNumber uniqueness.
    - Checks representative username uniqueness.
4. Constructs Value Objects: `VATNumber`, `Address`, `Email`, and `PhoneNumber`.
5. Creates a `Customer` entity with VATNumber and address.
6. Creates a `CustomerRepresentative` entity with email and phone VOs.
7. Creates a `SystemUser` for the representative with role `REPRESENTATIVE`.
8. Persists the customer and representative in the repository.

### 5.2 Validation through Value Objects

- Essential data is encapsulated within Value Objects that guarantee validity and immutability.
- For example, creating an empty `Address` or null `VATNumber` is impossible.
- Validation errors throw exceptions before any persistence happens.

---

## 6. Notes

- Passwords for the representative must be securely stored (hashed + salted).
- Errors like duplicate VAT or username must be handled and reported to the UI.
- The architecture promotes immutability and encapsulation of domain rules within Value Objects.

---
