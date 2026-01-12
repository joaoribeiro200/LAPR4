# US372 - Check Shows Dates Implementation

## Overview

US372 allows customer representatives to check the dates and details of their scheduled shows through the customer app. This functionality provides customers with visibility into their confirmed drone shows.

## Implementation Details

### Architecture

The implementation follows the established socket-based architecture:

```
Customer App (UI) → TcpServerClient → Server Command → Core Controller → Domain/Repository
```

### Components

#### 1. Core Layer - CheckShowsDatesController
- **Location**: `shodrone/core/src/main/java/com/shodrone/showManagement/application/CheckShowsDatesController.java`
- **Purpose**: Business logic for retrieving scheduled shows for authenticated customer
- **Key Features**:
  - Validates user has REPRESENTATIVE role
  - Finds customer associated with authenticated user
  - Retrieves accepted proposals (which represent scheduled shows)
  - Returns sorted list of show schedules

#### 2. ShowScheduleDTO
- **Location**: `shodrone/core/src/main/java/com/shodrone/showManagement/application/ShowScheduleDTO.java`
- **Purpose**: Data transfer object for show schedule information
- **Fields**: proposalId, date, time, location, duration, totalDrones, status

#### 3. Server Command - CheckShowsDatesCommand
- **Location**: `shodrone/socket/customerapp/server/src/main/java/commands/CheckShowsDatesCommand.java`
- **Purpose**: Handles CHECK_SHOWS_DATES requests from customer app
- **Features**:
  - Uses CheckShowsDatesController for business logic
  - Returns JSON response with show schedule data
  - Handles authorization and error cases

#### 4. Client Communication
- **Location**: `shodrone/socket/customerapp/client/src/main/java/server/TcpServerClient.java`
- **Method**: `checkShowsDates()`
- **Purpose**: Sends CHECK_SHOWS_DATES request to server

#### 5. Customer App UI - CheckShowsDatesUI
- **Location**: `shodrone/app/customer-app/console/src/main/java/com/shodrone/presentation/shows/CheckShowsDatesUI.java`
- **Purpose**: Console UI for displaying scheduled shows
- **Features**:
  - Tabular display of show information
  - Handles empty state gracefully
  - Error handling for unauthorized access

#### 6. Menu Integration
- **Location**: `shodrone/app/customer-app/console/src/main/java/com/shodrone/presentation/CustomerMainMenu.java`
- **Addition**: "📅 Check Shows Dates" menu option

### Protocol Integration

- **OpCode**: `CHECK_SHOWS_DATES(12)` added to protocol
- **Command Factory**: Updated to route CHECK_SHOWS_DATES to CheckShowsDatesCommand

### Business Logic

The system considers **accepted proposals** as scheduled shows. When a customer representative requests to check show dates:

1. System validates the user has REPRESENTATIVE role
2. Finds the customer associated with the authenticated user
3. Retrieves all accepted proposals for that customer
4. Extracts show details from the originating show requests
5. Returns sorted list by date and time

### Data Model

Shows are represented through the relationship:
```
ShowRequest (date, time, location, duration) 
    ↓ (generates)
ShowProposal (with status ACCEPTED = scheduled show)
```

### Testing

Unit tests provided for CheckShowsDatesController covering:
- Valid customer with scheduled shows
- Customer with no scheduled shows
- Unauthorized access
- Multiple shows sorted by date
- Edge cases

## Usage Instructions

### For Customer Representatives:

1. **Login** to the customer app with representative credentials
2. **Navigate** to main menu
3. **Select** "📅 Check Shows Dates" option
4. **View** the displayed schedule showing:
   - Date and time of each show
   - Location
   - Duration
   - Number of drones
   - Status

### Sample Output:
```
=== 📅 Check Scheduled Shows ===

🎆 Your Scheduled Shows:
────────────────────────────────────────────────────────────────────────────────
Date         Time     Location             Duration Drones   Status      
────────────────────────────────────────────────────────────────────────────────
2024-06-15   19:00    City Park            60min    5        ACCEPTED    
2024-06-20   20:30    Downtown Square      90min    8        ACCEPTED    
────────────────────────────────────────────────────────────────────────────────
📊 Total scheduled shows: 2
```

## Error Handling

- **Unauthorized Access**: Clear message if user doesn't have REPRESENTATIVE role
- **No Shows**: Friendly message when no scheduled shows exist
- **Connection Issues**: Graceful handling of server communication errors
- **Data Parsing**: Proper error handling for JSON response parsing

## Security

- Authentication required (user must be logged in)
- Authorization check (only REPRESENTATIVE role can access)
- Data isolation (customers only see their own shows)

## Integration Notes

- Compatible with existing socket infrastructure
- Follows established UI patterns
- Integrates seamlessly with authentication system
- Uses existing domain entities (ShowProposal, ShowRequest)

## Future Enhancements

Potential improvements could include:
- Filtering by date range
- Export functionality
- Show details view
- Cancellation capabilities
- Real-time status updates
