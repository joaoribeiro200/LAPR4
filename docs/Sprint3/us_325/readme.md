# US 325 - List Maintenance History of a Drone

## 1. Context

This user story enables a Drone Tech to view the maintenance history of a specific drone between two dates. The system allows filtering maintenance records by date range and provides detailed information about each maintenance record.

### 1.1 List of issues

**Analysis:**
- Determine how a Drone Tech can view maintenance history
- Implement date range filtering functionality
- Design the display format for maintenance records
- Handle cases where no records are found

**Design:**
- Define the interaction between UI, controller, and service layers
- Design the date range filtering logic
- Plan the display format for maintenance records

**Implementation:**
- Implement the `ListMaintenanceHistoryUI`, `ListMaintenanceHistoryController`, and service methods
- Add date range filtering functionality
- Implement proper error handling and user feedback

**Test:**
- Unit tests for `ListMaintenanceHistoryController`
- Unit tests for date range filtering functionality

---

## 2. Requirements

**US325** - As a Drone Tech, I want to list a drone's maintenance history between two dates.

**Acceptance Criteria:**
- The system must allow a Drone Tech to view maintenance history for any drone
- The system must support filtering maintenance records by date range
- The system must display detailed information for each maintenance record:
  - Record ID
  - Maintenance Type ID
  - Description
  - Recorded date and time
  - Current usage time
  - User who registered the maintenance
- The system must validate user permissions (DRONE_TECH or POWER_USER)
- The system must provide clear feedback when no records are found
- The system must validate date inputs and ensure end date is after start date
- The system must include both start and end dates in the range (inclusive)
- The system must handle empty result sets gracefully

**Client Clarifications:**
- What happens if there is no maintenance between the selected dates? R: It may indicate that there are no maintenance records during that period.
- Are the dates inclusive? For example, should maintenance be performed exactly on the start or end date? R: It makes sense for the start and end dates to be included.

**Dependencies/References:**
- **US321 (Add Maintenance Type):** Maintenance types must exist in the system
- **US322 (List Maintenance Types):** Users need to be able to view maintenance types
- **US324 (Add Maintenance Record):** Maintenance records must exist to be listed

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary domain entities involved are:
- **`Drone`**: Represents a drone in the system
- **`RecordMaintenance`**: Represents a maintenance record with:
  - Maintenance type ID
  - Description
  - Recorded date and time
  - Current usage time
  - User who registered the maintenance
  - Associated drone

![Domain model](png\domain-model\us325-domain-model-US325___Domain_Model.png)

---

## 4. Design

### 4.1. Design Decisions

1. **Date Range Filtering:**
   - Decision: Implement filtering at the domain level using Drone's RecordHistory
   - Alternative Considered: Filtering at the service level
   - Justification: Domain-level filtering maintains encapsulation and follows DDD principles

2. **Display Format:**
   - Decision: Use a tabular format with chronological ordering
   - Alternative Considered: Tree view grouped by maintenance type
   - Justification: Tabular format is more familiar to users and easier to scan

3. **Error Handling:**
   - Decision: Validate date range before filtering records
   - Alternative Considered: Let application handle invalid dates
   - Justification: Early validation provides better user feedback and reduces processing load

4. **Performance:**
   - Decision: Implement pagination for large result sets
   - Alternative Considered: Load all records at once
   - Justification: Pagination prevents memory issues with large datasets

### 4.2. Realization

#### System Sequence Diagram (SSD)

![US325 - System Sequence Diagram](png\system-sequence-diagram\us325-ssd-US325___System_Sequence_Diagram.png)

#### Class Diagram

![US325 - Class Diagram](png\class-diagram\us325-class-diagram-US325___Class_Diagram.png)

---

## 5. Test Planning and Results

### 5.1. Unit Tests

The following unit tests were implemented in `ListMaintenanceHistoryControllerTest.java`:

1. **Drone Listing Tests:**
   ```java
   @Test
   void ensureListAllDronesReturnsAllDrones();
   ```
   - Verifies that all drones are correctly retrieved
   - Tests the basic functionality of listing available drones
   - Result: ✅ PASSED

2. **Date Range Filtering Tests:**
   ```java
   @Test
   void ensureListMaintenanceRecordsBetweenDatesReturnsCorrectRecords();
   @Test
   void ensureListMaintenanceRecordsBetweenDatesThrowsExceptionForInvalidDateRange();
   @Test
   void ensureListMaintenanceRecordsBetweenDatesHandlesEmptyResultSet();
   ```
   - Verifies correct filtering of records by date range from Drone's RecordHistory
   - Tests validation of invalid date ranges
   - Tests handling of empty result sets
   - Results: ✅ PASSED

3. **Drone Validation Tests:**
   ```java
   @Test
   void ensureListMaintenanceRecordsBetweenDatesThrowsExceptionForNonExistentDrone();
   @Test
   void ensureListAllMaintenanceRecordsThrowsExceptionForNonExistentDrone();
   ```
   - Verifies proper error handling for non-existent drones
   - Tests both filtered and unfiltered listing scenarios
   - Results: ✅ PASSED

4. **Complete Listing Tests:**
   ```java
   @Test
   void ensureListAllMaintenanceRecordsReturnsAllRecords();
   ```
   - Verifies retrieval of all maintenance records from Drone's RecordHistory
   - Tests the unfiltered listing functionality
   - Result: ✅ PASSED

### 5.2. Manual Tests

1. **User Interface:**
   - Verify date input format (dd/MM/yyyy)
   - Verify error messages for:
     - Invalid date format
     - End date before start date
     - Future dates
     - Non-existent drone
     - Empty result set
   - Results: ✅ PASSED

2. **Performance:**
   - Test with date ranges spanning multiple years
   - Results: ✅ PASSED

---

## 6. Implementation

Key implementation decisions:

1. **Date Handling:**
   - Date range validation is performed before filtering records

2. **Error Messages:**
   - Custom error messages for each validation case
   - Clear instructions for date format

---

## 7. Demonstration

1. **List Drones Screen:**
   - Shows all available drones with their serial numbers and status
   - User can select a drone to view its maintenance history

2. **Date Range Selection:**
   - User can choose to filter by date range
   - Date input format is dd/MM/yyyy
   - Clear validation messages for invalid dates

3. **Maintenance History Display:**
   - Each record displays:
     - Record ID
     - Maintenance Type ID
     - Description
     - Recorded date and time
     - Current usage time
     - User who registered the maintenance

---

## 8. Observations

### 8.1. Technical Observations

1. **Domain Model:**
   - The maintenance records are part of the Drone aggregate
   - Date filtering is done at the domain level
   - No additional repository needed for maintenance records

2**Error Handling:**
   - Clear error messages for invalid inputs
   - Proper validation of date ranges
   - Graceful handling of non-existent drones

### 8.2. Possible Improvements

1. **Potential Enhancements:**
   - Add sorting options for maintenance records
   - Implement export functionality for maintenance history
   - Add filtering by maintenance type

2. **Considerations:**
   - Monitor performance with large record sets
   - Consider implementing caching for frequently accessed records

---
