# US 316 - Send show proposal to the customer

## 1. Context

This User Story describes the process for a CRM Collaborator to generate a PDF document based on an existing `ShowProposal`. The generated PDF represents the final proposal document that will be shared with the customer.

### 1.1 List of issues

**Analysis:**
-   The PDF must be generated only from a valid and existing `ShowProposal`.
-   A `ShowProposal` must be in `DRAFT` status to be generated into a PDF.
-   The PDF should reflect data from the proposal, such as the number of drones, template content, figures, and proposed drone configurations.
-   The generation must embed content from the associated `ProposalTemplate`.
-   Only authorized users should be allowed to generate the PDF.

**Design:**
-   Define the interaction between `GeneratePDFUI`, `GeneratePDFProposalController`, and the domain services responsible for PDF generation.
-   Design a domain service or utility class for transforming a `ShowProposal` into a properly formatted PDF.
-   Define the output location or mechanism for delivering the generated file to the user.
-   Handle error scenarios such as missing proposal, incorrect status, or file system errors.

**Implementation:**
-   Implement `GeneratePDFProposalController` to encapsulate access control and generation logic.
-   Create or integrate a service (e.g., `PDFGeneratorService`) that takes a `ShowProposal` and generates a PDF.
-   Implement input validation and ensure that only proposals in the correct state are processed.
-   Ensure the `ShowProposal` entity can be queried and serialized with all required fields.

**Test:**
-   Generate PDF for a valid `ShowProposal` with all required data.
-   Attempt to generate a PDF for a `ShowProposal` in a non-DRAFT status.
-   Attempt to generate a PDF for a non-existent proposal ID.
-   Ensure only users with `CRM_COLLABORATOR` or `POWER_USER` roles can initiate generation.
-   Validate the structure and content of the resulting PDF (includes template, drone info, figures).
-   Test with different proposal configurations and template contents.

---

## 2. Requirements

**US316** - As CRM Collaborator, I want to generate a PDF from a `ShowProposal` so that I can share it with the customer.

**Acceptance Criteria:**
-   The system allows generation of a PDF from an existing `ShowProposal`.
-   The `ShowProposal` must be in `DRAFT` status.
-   The user must have the `CRM_COLLABORATOR` or `POWER_USER` role.
-   The resulting PDF includes:
    -   Template content (`ProposalTemplate.templateContent`)
    -   Total number of drones
    -   List of figures
    -   List of proposed drone configurations
-   The PDF is generated and saved to disk or presented for download.
-   An error is shown if:
    -   The proposal doesn't exist
    -   The proposal is not in `DRAFT` status
    -   The user lacks permissions

**Dependencies/References:**
-   US310 - Create Show Proposal
-   US311 - Add drones to proposal
-   US312 - Add figures to proposal
-   PDF generation library (e.g., iText, Apache PDFBox)

---

## 3. Analysis

### 3.1 Domain Model

Main entities involved:
-   **ShowProposal**:
    -   status: must be `DRAFT`
    -   template: reference to `ProposalTemplate`
    -   figures: list of `Figure`
    -   proposedDroneModels: list of `ProposedDroneConfiguration`
    -   totalNumberOfDrones

-   **ProposalTemplate**:
    -   templateContent: base textual content for the proposal

-   **Figure**:
    -   name, description, visual elements (if any)

-   **ProposedDroneConfiguration**:
    -   droneModel: reference to `DroneModel`
    -   quantity: integer

-   **DroneModel**:
    -   name, specs (e.g., max flight time)

#### Domain Model Diagram

![US316 - Domain Model](png/domain-model/US316_Domain_Model.png)

---

## 4. Design

| Interaction ID | Description | Class |
|----------------|-------------|-------|
| Step 1 | Display proposals in `DRAFT` status and ask user to select one | `GeneratePDFUI` |
| Step 2 | Pass the selected `ShowProposal ID` to the controller | `GeneratePDFProposalController` |
| Step 3 | Check user authorization | `AuthorizationService` |
| Step 4 | Retrieve the `ShowProposal` by ID | `ShowProposalRepository` |
| Step 5 | Validate status is `DRAFT` | `GeneratePDFProposalController` |
| Step 6 | Generate the PDF using domain service | `PDFGeneratorService` |
| Step 7 | Save or display the resulting file | `GeneratePDFUI` or PDF service |

### 4.1 Realization

#### System Sequence Diagram

![US316 - SSD](png/system-sequence-diagram/US316_Sequence_Diagram.png)

#### Class Diagram

![US316 - Class Diagram](png/class-diagram/US316_Class_Diagram.png)

---

## 5. Implementation

### 5.1 UI Layer

- **GeneratePDFUI**:
    - Lists proposals in `DRAFT` status.
    - Prompts user to enter a `ShowProposal ID`.
    - Invokes controller to generate the PDF.
    - Shows result (success message or error).

### 5.2 Application Layer

- **GeneratePDFProposalController**:
    - Ensures caller is authorized (`CRM_COLLABORATOR`, `POWER_USER`).
    - Retrieves the proposal using `ShowProposalRepository`.
    - Validates the status is `DRAFT`.
    - Calls `PDFGeneratorService` to generate the file.
    - Returns success or error.

- **GeneratePDFProposalUseCase** (interface):
    - `void generatePDF(Long showProposalId);`

- **PDFGeneratorService**:
    - Reads the `ShowProposal` object.
    - Uses its `templateContent`, `totalNumberOfDrones`, `figures`, and `proposedDroneModels`.
    - Generates PDF via library (e.g., iText).
    - Saves the PDF file to disk or makes it downloadable.

### 5.3 Domain Layer

-   No changes to domain entities required.
-   Domain entities must expose all needed getters and content.

### 5.4 Infrastructure Layer

-   `ShowProposalRepository` must support `ofIdentity(Long id)` method.
-   PDF output location configurable in `application.properties` or hardcoded initially.

---

## 6. Integration/Demonstration

Steps:
1.  **Preconditions**: At least one `ShowProposal` must exist and be in `DRAFT` status.
2.  **UI Access**: Add `GeneratePDFProposalAction` to menu.
3.  **Happy Path**:
    - Login as CRM Collaborator.
    - Select a valid `ShowProposal`.
    - Generate PDF. Verify file is created.
4.  **Error Handling**:
    - Proposal not found → show error.
    - Proposal not in DRAFT → show error.
    - User unauthorized → block access.

---

## 7. Observations

-   PDF generation uses textual template and adds tabular data for drones and figures.
-   Generation should ideally be idempotent (doesn't mutate state).
-   The design is open for extension (e.g., adding graphics, branding).
-   Template content is assumed to be rich text or HTML-compatible for formatting.
-   A follow-up US can define the sending of this PDF via email or other distribution.

---
