# US 328 - List Drones Needing Preventive Maintenance

## 1. Context

This user story enables a Drone Tech to identify drones that require preventive maintenance based on their usage time since the last maintenance reset. The system calculates the effective usage time for each drone by considering usage logs since the most recent maintenance that resets the usage counter, and compares this against the maintenance threshold defined in the drone model. This functionality is critical for proactive maintenance scheduling and preventing drone failures.

### 1.1 List of issues

**Analysis:**
- Determine how to calculate effective usage time since last maintenance reset
- Implement logic to identify maintenance types that reset usage counters
- Handle complex scenarios with multiple maintenance records and usage logs
- Ensure proper chronological ordering of maintenance and usage events

**Design:**
- Define the interaction between UI, controller, and domain layers
- Design the algorithm for calculating usage since last reset
- Plan the date filtering logic for historical analysis
- Handle edge cases where no maintenance reset has occurred

**Implementation:**
- Implement the `ListDronesNeedingPreventiveMaintenanceUI`, `ListDronesNeedingPreventiveMaintenanceController`, and calculation logic
- Implement proper error handling and user feedback
- Ensure accurate chronological calculations

**Test:**
- Only teste for the domain `UsageLog` and `RecordMaintenance`

---

## 2. Requirements

**US328** - As a Drone Tech, I want to list drones needing preventive maintenance.

**Acceptance Criteria:**
- The system must allow a Drone Tech to list drones requiring preventive maintenance
- The system must support analysis for today's date or a specified reference date
- The system must calculate effective usage time since the last maintenance that resets the usage counter
- The system must compare calculated usage against the drone model's maintenance threshold
- The system must include drones where effective usage >= maintenance threshold
- The system must validate user permissions (DRONE_TECH or POWER_USER)
- The system must handle date input validation (dd/MM/yyyy format)
- The system must display comprehensive drone information:
  - Drone ID
  - Serial Number
  - Model Name
  - Current Status
- The system must provide clear feedback when no drones need maintenance
- The system must handle cases where maintenance types or drones are not found
- The system must consider only maintenance records and usage logs up to the specified date
- The system must identify the most recent maintenance that resets usage time before the reference date

**Dependencies/References:**
- **Maintenance Management:** Requires maintenance types with reset usage time configuration
- **Usage Tracking:** Requires usage logs with accurate timestamps
- **Drone Models:** Requires maintenance threshold configuration in drone models
- **User Management:** Requires proper authentication and authorization for Drone Tech role

---

## 3. Analysis

### 3.1 Domain Model Extract

The relevant domain concepts for this user story include:

- **Drone**: The main aggregate root containing usage logs and maintenance records
- **DroneModel**: Defines the maintenance threshold for each drone type
- **UsageLog**: Records individual usage sessions with timestamps
- **RecordMaintenance**: Records maintenance activities with maintenance type references
- **MaintenanceType**: Defines whether a maintenance activity resets the usage counter

### 3.2 Business Algorithm

The core algorithm for determining preventive maintenance needs:

1. **For each drone in the system:**
   - Get all maintenance records up to the reference date
   - Identify the most recent maintenance that resets usage time
   - Sum all usage logs after the last reset (or from beginning if no reset)
   - Compare total usage against the drone model's maintenance threshold
   - Include drone in results if usage >= threshold

2. **Date-based filtering:**
   - Only consider maintenance records recorded on or before the reference date
   - Only consider usage logs recorded on or before the reference date
   - Maintain chronological accuracy for all calculations

---

## 4. Design

### 4.1 Architecture Overview

The implementation follows a layered architecture:

- **Presentation Layer**: `ListDronesNeedingPreventiveMaintenanceUI` handles user interactions
- **Application Layer**: `ListDronesNeedingPreventiveMaintenanceController` coordinates business operations
- **Domain Layer**: `Drone`, `MaintenanceType`, `RecordMaintenance`, and related entities manage business logic
- **Infrastructure Layer**: Repository patterns for data persistence

### 4.2 Class Diagram

![Class Diagram](png\class-diagram\us328_class_diagram.png)

The main classes and their relationships:

- `ListDronesNeedingPreventiveMaintenanceUI`: User interface for listing drones needing maintenance
- `ListDronesNeedingPreventiveMaintenanceController`: Application service coordinating operations
- `Drone`: Aggregate root containing usage logs and maintenance records
- `MaintenanceType`: Entity defining reset behavior for maintenance activities
- `DroneModel`: Entity defining maintenance thresholds

### 4.3 Sequence Diagram

![Sequence Diagram](png\system-sequence-diagram\us328_sequence_diagram.png)

### 4.4 Domain Model

![Domain Model](png\domain-model\us328_domain_model.png)

---

## 5. Implementation

### 5.1 Main Implementation Classes

The implementation consists of:

1. **ListDronesNeedingPreventiveMaintenanceUI**: Console interface providing date selection and results display
2. **ListDronesNeedingPreventiveMaintenanceController**: Application controller managing business operations and calculations
3. **Usage Calculation Algorithm**: Complex logic for determining effective usage since last reset
4. **Domain Integration**: Leveraging existing drone, maintenance, and usage domain models

### 5.2 Key Implementation Details

#### Usage Calculation Algorithm
```java
private int calculateUsageSinceReset(Drone drone, LocalDate date) {
    LocalDateTime lastResetDate = null;

    // Find the most recent maintenance that resets usage time
    for (RecordMaintenance record : drone.getRecordHistory()) {
        MaintenanceType maintenanceType = getMaintenanceType(record.maintenanceTypeId());
        
        if (maintenanceType.getResetsUsageTime()) {
            LocalDateTime recordDate = record.recordedAt();
            if (!recordDate.toLocalDate().isAfter(date)) {
                if (lastResetDate == null || recordDate.isAfter(lastResetDate)) {
                    lastResetDate = recordDate;
                }
            }
        }
    }

    // If no reset found, start from the beginning of time
    if (lastResetDate == null) {
        lastResetDate = LocalDateTime.MIN;
    }

    // Sum usage logs after the last reset
    int totalUsage = 0;
    for (UsageLog log : drone.getUsageLogs()) {
        LocalDateTime logDate = log.recordedAt();
        if (!logDate.toLocalDate().isAfter(date) && !logDate.isBefore(lastResetDate)) {
            totalUsage += log.sessionUsageTimeMinutes();
        }
    }

    return totalUsage;
}
```

#### Date Validation and Input Handling
The UI provides flexible date input:
- Option to use today's date automatically
- Manual date entry with validation (dd/MM/yyyy format)
- Proper error handling for invalid date formats
- User-friendly cancellation options

#### Authorization and Validation
The controller ensures proper authorization and handles business rule validation:
- User must have DRONE_TECH or POWER_USER role
- Maintenance types must exist and be accessible
- Date calculations must be chronologically accurate

### 5.3 Error Handling

The implementation provides comprehensive error handling:
- Validation of user permissions
- Date format validation and parsing errors
- Missing maintenance type handling
- Graceful handling of empty result sets
- Clear error messages for all failure scenarios

---

## 6. Integration/Demonstration

### 6.1 User Interface Flow

The UI provides a streamlined interface:

1. **Date Selection**: User chooses between today's date or manual date entry
2. **Date Input**: If manual, user enters date in dd/MM/yyyy format with validation
3. **Processing**: System calculates usage for all drones based on the reference date
4. **Results Display**: System shows drones needing maintenance with detailed information
5. **Empty Results**: Clear message when no drones need maintenance
6. **Error Handling**: Appropriate messages for validation failures or system errors

### 6.2 Calculation Accuracy

The system ensures accurate calculations by:
- Maintaining chronological order of all events
- Properly handling timezone considerations
- Considering only events up to the specified reference date
- Accurately identifying the most recent reset maintenance
- Summing usage logs correctly within the calculated timeframe

### 6.3 Business Rule Enforcement

Key business rules are enforced throughout the process:
- Date-based filtering for historical accuracy
- Proper maintenance type reset identification
- Threshold comparison using drone model specifications
- Role-based authorization validation

---

## 7. Observations

### 7.1 Design Patterns Used

- **Domain-Driven Design**: Clear separation of domain logic and infrastructure concerns
- **Repository Pattern**: Data access abstraction through repository interfaces
- **Strategy Pattern**: Different maintenance types with varying reset behaviors
- **Template Method**: Consistent calculation algorithm across all drones

### 7.2 Technical Considerations

- The algorithm handles complex temporal relationships between maintenance and usage events
- The system maintains referential integrity between drones, maintenance records, and usage logs

### 7.3 Potential Improvements

- **Performance Optimization**: Caching or indexing for large datasets
- **Batch Processing**: Handle large numbers of drones more efficiently
- **Reporting Features**: Export maintenance analysis reports
- **Notification System**: Automatic alerts for drones approaching thresholds
- **Historical Trending**: Track maintenance patterns over time
- **Advanced Filtering**: Additional criteria beyond date and threshold
