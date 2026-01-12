# US 317 - Accept and Respond to Customer Show Proposals

## 1. Context

This user story enables a CRM Collaborator to manage show proposals that have received customer feedback. The system provides functionality to finalize proposals that customers have accepted and to respond to rejected proposals with clarifications before resending them. This functionality is crucial for the proposal lifecycle management, allowing CRM staff to convert customer-accepted proposals into scheduled shows and to handle customer objections professionally through a structured response process.

### 1.1 List of issues

**Analysis:**
- Determine how a CRM Collaborator can finalize customer-accepted proposals as scheduled
- Implement functionality to respond to customer-rejected proposals with CRM feedback
- Design the process for resending proposals after CRM response to rejections
- Handle proper status transitions throughout the proposal lifecycle
- Ensure proper tracking of customer feedback and CRM responses

**Design:**
- Define the interaction between UI, controller, and domain layers
- Design the proposal status state machine for proper transitions
- Plan the workflow for handling both accepted and rejected proposals
- Handle the relationship between proposals and their originating show requests

**Implementation:**
- Implement the `AcceptProposalAsCRMUI`, `AcceptProposalAsCRMController`, and domain methods
- Add proposal status management functionality to the `ShowProposal` domain class
- Implement proper error handling and user feedback
- Ensure proper persistence of proposal status changes and responses

**Test:**
- Unit tests for `ShowProposal`

---

## 2. Requirements

**US317** - As a CRM Collaborator, I want to accept and respond to customer show proposals.

**Acceptance Criteria:**
- The system must allow a CRM Collaborator to list proposals accepted by customers
- The system must allow finalizing customer-accepted proposals as SCHEDULED
- The system must allow listing proposals rejected by customers
- The system must allow responding to rejected proposals with CRM feedback
- The system must automatically resend proposals to customers after CRM response
- The system must validate proper proposal status transitions:
  - ACCEPTED_BY_CUSTOMER → SCHEDULED (when CRM finalizes)
  - REJECTED_BY_CUSTOMER → SENT_TO_CUSTOMER (when CRM responds and resends)
- The system must display comprehensive proposal information:
  - Proposal ID and details
  - Originating show request information
  - Customer feedback (for both accepted and rejected proposals)
  - Customer acceptance email reference (for accepted proposals)
- The system must validate user permissions (CRM_COLLABORATOR or POWER_USER)
- The system must require non-empty CRM responses for rejected proposals
- The system must clear previous feedback when resending after CRM response
- The system must update proposal timestamps when status changes occur
- The system must provide clear feedback for successful operations and error conditions

**Dependencies/References:**
- **Show Request Management:** Requires existing show requests that generated proposals
- **Proposal Management:** Requires proposals that have been sent to customers and received feedback
- **Customer Management:** Integration with customer feedback and email reference systems
- **User Management:** Requires proper authentication and authorization for CRM Collaborator role

---

## 3. Analysis

### 3.1 Domain Model Extract

The relevant domain concepts for this user story include:

- **ShowProposal**: The main aggregate root managing proposal lifecycle and status
- **ShowRequest**: The originating request that generated the proposal
- **ProposalStatus**: Enumeration managing proposal states throughout the lifecycle

### 3.2 Proposal Status State Machine

The proposal status transitions managed by this user story:

```
SENT_TO_CUSTOMER → ACCEPTED_BY_CUSTOMER (customer action, external)
SENT_TO_CUSTOMER → REJECTED_BY_CUSTOMER (customer action, external)
ACCEPTED_BY_CUSTOMER → SCHEDULED (CRM finalization, this US)
REJECTED_BY_CUSTOMER → SENT_TO_CUSTOMER (CRM response and resend, this US)
```

---

## 4. Design

### 4.1 Architecture Overview

The implementation follows a layered architecture:

- **Presentation Layer**: `AcceptProposalAsCRMUI` handles user interactions and proposal selection
- **Application Layer**: `AcceptProposalAsCRMController` coordinates business operations
- **Domain Layer**: `ShowProposal`, `ShowRequest`, and related entities manage business logic
- **Infrastructure Layer**: Repository patterns for data persistence

### 4.2 Class Diagram

![Class Diagram](png\class-diagram\us317_class_diagram.png)

The main classes and their relationships:

- `AcceptProposalAsCRMUI`: User interface for managing customer proposal responses
- `AcceptProposalAsCRMController`: Application service coordinating operations
- `ShowProposal`: Aggregate root managing proposal lifecycle and status transitions
- `ShowRequest`: Entity representing the original customer request
- `ProposalStatus`: Enumeration defining all possible proposal states

### 4.3 Sequence Diagrams

#### Finalize Accepted Proposal Sequence

![Finalize Accepted Proposal](png\system-sequence-diagram\us317_finalize_sequence.png)

#### Respond to Rejected Proposal Sequence

![Respond to Rejected Proposal](png\system-sequence-diagram\us317_respond_sequence.png)

### 4.4 Domain Model

![Domain Model](png\domain-model\us317_domain_model.png)

---

## 5. Implementation

### 5.1 Main Implementation Classes

The implementation consists of:

1. **AcceptProposalAsCRMUI**: Console interface providing menu-driven options for both finalization and response workflows
2. **AcceptProposalAsCRMController**: Application controller managing business operations and authorization
3. **ShowProposal.markAsAccepted()**: Domain method for finalizing accepted proposals as scheduled
4. **ShowProposal.respondAndResendToCustomer()**: Domain method for responding to rejections and resending
5. **Proposal Selection Logic**: UI helper methods for displaying and selecting from proposal lists

### 5.2 Key Implementation Details

#### Proposal Finalization Logic
```java
public void markAsAccepted() {
    if (this.status == ProposalStatus.ACCEPTED_BY_CUSTOMER) {
        this.status = ProposalStatus.SCHEDULED;
        this.updatedAt = LocalDateTime.now();
    } else {
        throw new IllegalStateException("Proposal can only be scheduled if it was Accepted by the Customer.");
    }
}
```

#### Response and Resend Logic
```java
public void respondAndResendToCustomer(String crmResponseText) {
    Preconditions.ensure(this.status == ProposalStatus.REJECTED_BY_CUSTOMER,
            "Proposal must be in REJECTED_BY_CUSTOMER status to be responded to and resent.");
    Preconditions.nonEmpty(crmResponseText, "CRM response cannot be empty.");

    this.crmResponse = crmResponseText;
    this.status = ProposalStatus.SENT_TO_CUSTOMER;
    this.feedback = null; // Clear previous customer feedback
    this.customerAcceptanceEmailReference = null;
    this.updatedAt = LocalDateTime.now();
}
```

#### Authorization and Validation
The controller ensures proper authorization and handles business rule validation:
- User must have CRM_COLLABORATOR or POWER_USER role
- Proposals must be in correct status for the intended operation
- CRM responses cannot be empty

### 5.3 User Interface Features

The UI provides comprehensive proposal management:
- **Menu-Driven Interface**: Clear options for finalization vs. response workflows
- **Proposal Listing**: Detailed display of proposals with relevant information
- **Proposal Selection**: Numbered selection with cancellation options
- **Feedback Display**: Shows customer feedback and email references
- **Error Handling**: Clear messages for validation failures and system errors

---

## 6. Integration/Demonstration

### 6.1 User Interface Flow

#### Finalization Workflow:
1. **Menu Selection**: User chooses "Finalize Customer-Accepted Proposals"
2. **Proposal Listing**: System displays all ACCEPTED_BY_CUSTOMER proposals
3. **Proposal Selection**: User selects proposal to finalize
4. **Confirmation**: System finalizes proposal as SCHEDULED
5. **Result Display**: Success message with proposal ID

#### Response Workflow:
1. **Menu Selection**: User chooses "Respond to Customer-Rejected Proposals and Resend"
2. **Proposal Listing**: System displays all REJECTED_BY_CUSTOMER proposals
3. **Proposal Selection**: User selects proposal to respond to
4. **Details Display**: System shows customer feedback and request details
5. **Response Input**: User enters CRM response text
6. **Processing**: System records response and resends proposal
7. **Result Display**: Success message with new status

---

## 7. Observations

### 7.1 Technical Considerations

- The system maintains referential integrity between proposals and show requests
- Status transitions are atomic and validated at the domain level
- The UI provides comprehensive information display for informed decision-making
- Error handling covers both business rule violations and system errors

### 7.2 Workflow Integration

This user story integrates with several other proposal management workflows:
- **Customer Response Processing**: Handles results of customer feedback (external process)
- **Proposal Creation**: Works with proposals created through other user stories
- **Show Scheduling**: Finalized proposals become scheduled shows
- **Customer Communication**: Resent proposals trigger customer notification (external process)

### 7.3 Potential Improvements

- **Bulk Operations**: Process multiple proposals simultaneously
- **Audit Trail**: Detailed history of all proposal status changes
- **Template Responses**: Pre-defined CRM response templates
- **Notification System**: Automatic alerts for new customer responses
- **Analytics Dashboard**: Tracking of proposal acceptance/rejection rates
- **Advanced Filtering**: Filter proposals by date, customer, or other criteria