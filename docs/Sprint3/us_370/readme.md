# US 370 - Access and Download a Show Proposal via Link/Code

## 1. Context

This User Story outlines the functionality enabling a Customer Representative (CR) to access and review a specific `ShowProposal` prepared for them. The CR will use a unique link or code, provided to them, to retrieve the proposal details within a customer-facing application and will have an option to download it.

### 1.1 List of issues

**Analysis:**
-   Define the mechanism for generating, storing, and invalidating the unique "link/code" (`ProposalAccessCode`).
-   Determine the association between the `ProposalAccessCode`, the `ShowProposal`, and the specific `Customer` or `CustomerRepresentative`.
-   Specify the comprehensive set of `ShowProposal` details to be displayed to the Customer Representative (drawing from details available in the backoffice, like those shown in `ListShowProposalsUI`).
-   Define the format for the downloadable proposal file (e.g., PDF).
-   Outline security measures for access code validation, preventing unauthorized access, and handling code expiration or misuse.
-   Clarify the nature of the "App" – whether it's an existing customer portal or a new interface.

**Design:**
-   Design the API endpoint(s) for the customer-facing application to submit an access code and retrieve proposal details.
-   Design an additional API endpoint for downloading the proposal as a file.
-   Define the `ProposalAccessCode` entity (or equivalent mechanism) including its attributes (e.g., code, associated proposal, customer, expiry date, status).
-   Specify the Data Transfer Object (DTO) for presenting `ShowProposal` details to the customer.
-   Outline the components or services responsible for generating the downloadable proposal document.
-   Detail error handling for scenarios like invalid/expired codes, proposal not found, or unauthorized access attempts.

**Implementation:**
-   Implement the backend API endpoints (e.g., using Spring Boot REST controllers) to handle requests with the access code.
-   Implement the service layer logic to validate the code, fetch the `ShowProposal`, perform authorization checks, and prepare the data for the response.
-   Implement the `ProposalAccessCode` entity and its repository for persistence and lookup.
-   Develop the document generation service if a downloadable file (e.g., PDF) is required, using proposal data and potentially a template.
-   (If a customer application UI is part of this scope) Implement the UI elements for code input, proposal detail display, and the download action.
-   Integrate security best practices: secure code generation, HTTPS, input validation, and authorization.

**Test:**
-   Verify that a CR can successfully retrieve and view the correct `ShowProposal` details using a valid access code.
-   Confirm that the proposal can be downloaded in the specified format.
-   Test system behavior with invalid, expired, or already used access codes.
-   Test scenarios where an access code is valid but the associated proposal is in a state not meant for customer viewing (e.g., retracted).
-   If customer authentication is present in the "App", test that a CR from one company cannot access a proposal for another company even if they have a code (requires linking code/proposal to a customer entity).
-   Ensure all relevant proposal details (as seen in backoffice views like `ListShowProposalsUI`) are accurately presented to the customer.
-   Verify appropriate error messages are displayed for all failure scenarios.

---

## 2. Requirements

**US370** - As a Customer Representative, I want to have access to a show proposal of mine in the App using a provided link/code, so that I can review its details and potentially download it.

**Acceptance Criteria:**
-   The system must provide an interface in the customer-facing "App" for the Customer Representative to enter a unique link or access code.
-   Upon submission of a valid and active access code, the system must retrieve and display the details of the corresponding `ShowProposal`.
-   The displayed proposal details should include: Show Request information, total number of drones, status, proposed drone models and quantities, figures, estimated duration, associated template name, and link to simulation video (if available).
-   The system must offer an option to download the `ShowProposal`, likely as a formatted document (e.g., PDF).
-   If the entered access code is invalid, expired, already used, or does not correspond to an accessible proposal, the system must display a clear and user-friendly error message.
-   The access code should grant access only to the specific proposal it is linked to.
-   (Security Consideration) The system should ensure that a `ProposalAccessCode` is unique and tied to a specific customer or proposal to prevent unauthorized cross-customer access.

**Dependencies/References:**
-   **User Stories for Prerequisite Data:**
    -   US310 - Create Show Proposal (A `ShowProposal` must exist and be in a state suitable for sharing with the customer).
-   **User Stories for Related Functionality:**
    -   USXXX - Generate and Communicate Proposal Access Code (A mechanism to create and provide the unique code to the CR).
    -   US371 - Accept/reject proposal (The CR might take this action after reviewing the proposal accessed via US370).
-   **Referenced Information Structure:**
    -   The details displayed for a `ShowProposal` in the backoffice (e.g., via `ListShowProposalsUI`) serve as a reference for the information that should be made available to the customer.

---

## 3. Analysis

### 3.1 Domain Model (DM)

The primary domain entities involved are:

-   **`ShowProposal` (Aggregate Root)**: The core entity being accessed.
    -   `id`: Unique identifier.
    -   `originatingShowRequest`: Reference to the `ShowRequest`.
    -   `totalNumberOfDrones`: Number of drones.
    -   `figures`: List of `Figure` objects.
    -   `proposedDroneModels`: List of `ProposedDroneConfiguration` objects.
    -   `template`: Reference to the `ProposalTemplate`.
    -   `status`: Current status (e.g., `SENT_TO_CUSTOMER`, `DRAFT`).
    -   `simulationVideoLink`: Link to a simulation video.
    -   `customer`: Reference to the `Customer` entity this proposal is for.

-   **`ProposalAccessCode` (Entity or Value Object, new for this US)**: Manages access via unique codes.
    -   `codeValue`: The unique string code (e.g., UUID, cryptographically random string).
    -   `showProposal`: A mandatory reference to the `ShowProposal` it grants access to.
    -   `customer`: A reference to the `Customer` this code is intended for (for authorization).
    -   `createdAt`: Timestamp of creation.
    -   `expiresAt`: Timestamp for code expiry (optional, but recommended).
    -   `status`: (e.g., `ACTIVE`, `USED`, `EXPIRED`, `REVOKED`).

-   **`CustomerRepresentative` (Actor)**: The user interacting with the system.
-   **`Customer` (Aggregate Root)**: Linked to `ShowProposal` and `CustomerRepresentative`.
-   **`ShowRequest`**, **`Figure`**, **`ProposedDroneConfiguration`**, **`DroneModel`**, **`ProposalTemplate`**: Existing entities whose data forms part of the `ShowProposal`.

The `ProposalAccessCode` acts as a secure token, linking a specific `ShowProposal` to a means of external access. The information displayed to the customer via this US would be a subset or a formatted version of the `ShowProposal` data, similar to what `ListShowProposalsUI` presents internally but tailored for customer viewing.

#### Domain Model Diagram

![US370 - Domain Model](png/domain-model/US370_Domain_Model.png)
*(Conceptual diagram showing `ProposalAccessCode` linked to `ShowProposal` and `Customer`. `ShowProposal` would show its relations to `ShowRequest`, `Figure`, `ProposedDroneConfiguration`, etc.)*

---

## 4. Design

The design assumes a customer-facing application (web or mobile) that interacts with backend APIs.

| Interaction ID | Question: What component is responsible for?                                    | Answer                                                                      |
|----------------|---------------------------------------------------------------------------------|-----------------------------------------------------------------------------|
| Step 1         | ...displaying an input field for the access code in the Customer App?           | Customer App UI                                                             |
| Step 2         | ...sending the access code to the backend API?                                  | Customer App Client-Side Logic                                              |
| Step 3         | ...receiving the API request with the access code?                              | `ProposalAccessController` (e.g., REST API endpoint)                        |
| Step 4         | ...validating the access code's format and existence?                           | `ProposalAccessService` (using `ProposalAccessCodeRepository`)              |
| Step 5         | ...checking if the code is active, not expired, and linked to a valid customer? | `ProposalAccessService`                                                     |
| Step 6         | ...retrieving the full `ShowProposal` details based on the validated code?      | `ProposalAccessService` (using `ShowProposalRepository`)                    |
| Step 7         | ...transforming `ShowProposal` entity data into a customer-friendly DTO?        | `ProposalAccessService` or a dedicated mapper                               |
| Step 8         | ...returning the proposal DTO (or error) to the Customer App?                   | `ProposalAccessController`                                                  |
| Step 9         | ...handling a request to download the proposal?                                 | `ProposalAccessController` (separate endpoint)                              |
| Step 10        | ...orchestrating the generation of the proposal document (e.g., PDF)?           | `ProposalAccessService` (delegating to `ProposalDocumentGenerationService`) |
| Step 11        | ...returning the generated document file to the Customer App?                   | `ProposalAccessController`                                                  |

### 4.1 Realization

#### API Endpoints (Conceptual):
-   `GET /api/v1/customer/proposals/access/{accessCode}`: Retrieves proposal details.
-   `GET /api/v1/customer/proposals/access/{accessCode}/download`: Downloads the proposal file.

#### System Sequence Diagram (SSD) - Accessing Proposal Details

![US370 - SSD Access Proposal](png/sequence-diagram/US370_SSD_Access_Proposal.png)
*(Conceptual SSD: CR enters code in App -> App sends GET request to API -> API validates code -> API fetches proposal -> API returns details -> App displays details)*

#### Class Diagram

![US370 - Class Diagram](png/class-diagram/US370_Class_Diagram.png)
*(Conceptual Class Diagram: `CustomerAppUI`, `ProposalAccessController`, `ProposalAccessService`, `ProposalAccessCode`, `ProposalAccessCodeRepository`, `ShowProposal`, `ShowProposalRepository`, `CustomerShowProposalDTO`, `ProposalDocumentGenerationService`.)*

---

## 5. Implementation

### 5.1 Customer Application Layer (Conceptual)
-   **UI for Access Code**: A screen/page where the CR can input the access code.
-   **Proposal Display View**: A screen/page to render the details of the fetched `ShowProposal`.
-   **Download Trigger**: A button or link to initiate the download of the proposal document.
-   **Client-Side Logic**: To make API calls to the backend, handle responses, and display data or errors.

### 5.2 Backend Application Layer (e.g., Spring Boot)
-   **`ProposalAccessController` (REST Controller)**:
    -   Handles `GET /api/v1/customer/proposals/access/{accessCode}`:
        -   Receives `accessCode`.
        -   Calls `proposalAccessService.getProposalByAccessCode(accessCode)`.
        -   Returns `CustomerShowProposalDTO` or an appropriate HTTP error response.
    -   Handles `GET /api/v1/customer/proposals/access/{accessCode}/download`:
        -   Receives `accessCode`.
        -   Calls `proposalAccessService.downloadProposalDocument(accessCode)`.
        -   Returns a `ResponseEntity<Resource>` with the file and appropriate headers (e.g., `Content-Disposition`).
-   **`ProposalAccessService` (Application Service)**:
    -   `getProposalByAccessCode(String accessCode)`:
        -   Retrieves `ProposalAccessCode` entity using `proposalAccessCodeRepository.findByCodeValueAndStatus(accessCode, AccessCodeStatus.ACTIVE)`.
        -   Validates: code exists, not expired, matches an active proposal.
        -   (If customer app has authentication) Verifies that the `Customer` associated with the `ProposalAccessCode` matches the authenticated customer.
        -   Fetches the `ShowProposal` using `showProposalRepository.findById()`.
        -   Maps the `ShowProposal` to `CustomerShowProposalDTO`.
        -   Returns the DTO.
    -   `downloadProposalDocument(String accessCode)`:
        -   Similar validation as above to get the `ShowProposal`.
        -   Calls `proposalDocumentGenerationService.generateProposalPdf(showProposal)` (or other format).
        -   Returns the document (e.g., as `byte[]` or `InputStreamResource`).
-   **`CustomerShowProposalDTO`**:
    -   A DTO tailored for customer viewing, containing fields like:
        -   `proposalId`, `showRequestTitle`, `customerName`, `status`, `totalDrones`, `estimatedDuration`.
        -   `List<DroneModelConfigDTO>` (model name, quantity).
        -   `List<FigureInfoDTO>` (figure name/ID).
        -   `templateName`, `simulationVideoUrl`.
        -   (Information similar to that presented by `ListShowProposalsUI` in the backoffice, but customer-focused).

### 5.3 Domain Layer
-   **`ProposalAccessCode` (Entity)**:
    -   `codeValue` (String, unique, indexed).
    -   `showProposal` (ManyToOne relationship to `ShowProposal`).
    -   `customer` (ManyToOne relationship to `Customer`).
    -   `createdAt` (Timestamp).
    -   `expiresAt` (Timestamp, nullable).
    -   `status` (Enum: `ACTIVE`, `USED`, `EXPIRED`, `REVOKED`).
    -   Constructor to generate a unique code and set initial status/expiry.
-   **`ShowProposal` (Aggregate Root)**:
    -   Existing entity. No new methods are strictly required for this US, but it's the source of data.
    -   Must have a clear association with a `Customer`.

### 5.4 Infrastructure Layer
-   **`ProposalAccessCodeRepository`**:
    -   Extends `JpaRepository<ProposalAccessCode, Long>` (or similar).
    -   `Optional<ProposalAccessCode> findByCodeValue(String codeValue);`
    -   `Optional<ProposalAccessCode> findByCodeValueAndStatus(String codeValue, AccessCodeStatus status);`
-   **`ShowProposalRepository`**: (Existing)
    -   `findById(Long id)`
-   **`ProposalDocumentGenerationService` (Interface)**:
    -   `byte[] generateProposalPdf(ShowProposal proposalData);`
-   **`PdfProposalDocumentGenerationService` (Implementation)**:
    -   Uses a library (e.g., iText, Apache PDFBox) to create a PDF from `ShowProposal` data, possibly using a predefined template.
-   **Security Components**:
    -   Mechanism for generating secure, unique access codes.

---

## 6. Integration/Demonstration

1.  **Prerequisites**:
    -   A `ShowProposal` exists in the system, linked to a `Customer`, and is in a status appropriate for customer review (e.g., `SENT_TO_CUSTOMER`).
    -   A `ProposalAccessCode` has been generated for this `ShowProposal` and `Customer`, and is `ACTIVE`.
    -   The Customer Representative has received this `accessCode`.
    -   The customer-facing "App" (or a test client for the API) is available.
2.  **Demonstration Steps**:
    -   The CR navigates to the designated section in the "App" to view a proposal.
    -   The CR enters the `accessCode`.
    -   **Successful Scenario**:
        -   The App calls the `GET /api/v1/customer/proposals/access/{accessCode}` endpoint.
        -   The backend validates the code, retrieves the `ShowProposal`, and returns its details as a `CustomerShowProposalDTO`.
        -   The App displays the proposal details clearly, including all relevant information (drone configurations, figures, duration, video link, etc.).
        -   The CR clicks a "Download Proposal" button.
        -   The App calls the `GET /api/v1/customer/proposals/access/{accessCode}/download` endpoint.
        -   The backend generates the proposal document (e.g., PDF) and returns it.
        -   The CR's browser prompts to save or open the downloaded file.
    -   **Error Scenarios**:
        -   Enter an invalid/malformed `accessCode`: API returns 400 or 404, App shows "Invalid code format."
        -   Enter a non-existent `accessCode`: API returns 404, App shows "Proposal not found or code is invalid."
        -   Enter an expired `accessCode`: API returns 403 or 410, App shows "This access code has expired."
        -   Enter an already used `accessCode` (if single-use): API returns 403 or 410, App shows "This access code has already been used."
3.  **Verification**:
    -   Confirm all data points from the `ShowProposal` are correctly displayed.
    -   Verify the downloaded document is well-formatted and contains accurate information.

---

## 7. Observations

-   This US focuses on providing read-only access and download capability for a specific proposal to a customer representative.
-   The security and uniqueness of the `ProposalAccessCode` are paramount. Codes should be non-sequential and hard to guess.
-   The lifecycle management of `ProposalAccessCode` (generation, activation, expiry, revocation) is crucial and might be handled by CRM Collaborators or automated processes in other related User Stories.
-   The "App" mentioned is assumed to be a customer-facing portal or application, separate from the backoffice console.
-   The structure of information to be displayed (as seen in `CustomerShowProposalDTO`) should be comprehensive, drawing parallels with the details available in backoffice views like `ListShowProposalsUI.java` but presented in a customer-friendly manner.
-   Consideration for rate limiting on the API endpoints using access codes can prevent abuse.
-   If the customer application supports user accounts, the `ProposalAccessCode` validation should ideally also check if the proposal belongs to the authenticated customer's organization for an added layer of security.