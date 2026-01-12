# US373 - Get Show Info

## 1. Context
As a Customer Representative, I want to view information about my company's show proposals, so that I can track their status and details.

## 2. Requirements
- The system must allow a Customer Representative to view all show proposals associated with their company
- The system must display for each proposal:
  - Proposal ID
  - Show Request ID
  - Total number of drones
  - Status
  - Drone models and quantities
  - Figures
  - Estimated duration
  - Template name (if any)
  - Simulation video link (if any)
  - Feedback (if any)
  - CRM response (if any)
- The system must ensure that representatives can only view proposals from their own company
- The system must handle the communication between the customer app and server securely

## 3. Analysis
- The customer app needs to communicate with the server to fetch proposal information
- The server needs to:
  - Validate the user's session
  - Find the customer associated with the representative
  - Retrieve all proposals for that customer
  - Convert the proposals to DTOs for client consumption
- The client needs to:
  - Display the proposals in a user-friendly format
  - Handle any errors from the server

## 4. Domain Model
The domain model shows the relationships between:
- ShowProposal and its figures and drone configurations
- ShowRequest and its originating customer
- Customer and its representatives
- The various entities involved in a show proposal

## 5. Design
### 5.1. System Sequence Diagram
The sequence diagram shows:
1. The Customer Representative executing the UI
2. The UI communicating with the server through the TCP client
3. The server validating the session and finding the customer
4. The server retrieving and filtering proposals
5. The server converting proposals to DTOs
6. The client displaying the proposals

### 5.2. Class Diagram
The class diagram shows:
- The UI components in the customer app
- The TCP client for server communication
- The server command handling the request
- The DTOs for data transfer
- The domain entities and repositories

## 6. Implementation
The implementation follows a client-server architecture:
- Customer App:
  - GetShowInfoUI: Handles user interaction and display
  - GetShowInfoAction: Creates the UI
  - TcpServerClient: Manages server communication
- Server:
  - GetShowInfoCommand: Handles the request
  - Uses repositories to find customer and proposals
  - Converts domain objects to DTOs
  - Returns JSON response

## 7. Observations
- The implementation uses a client-server architecture with TCP communication
- The server handles authentication and authorization
- Data is transferred using DTOs to avoid exposing domain objects
- The UI provides a clear and organized display of proposal information
- The system ensures representatives can only access their company's proposals
