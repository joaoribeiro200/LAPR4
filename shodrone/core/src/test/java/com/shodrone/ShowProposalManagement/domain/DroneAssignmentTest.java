package com.shodrone.ShowProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.showProposalManagement.domain.DroneAssignment;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the DroneAssignment domain entity.
 * Verifies the correct instantiation and enforcement of invariants.
 */
class DroneAssignmentTest {

    // Mocks for dependent objects
    @Mock
    private DroneType mockDroneType;
    @Mock
    private DroneModel mockDroneModel;
    @Mock
    private ShowProposalFigure mockShowProposalFigure;

    /**
     * Setup method to initialize mocks before each test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Test that the constructor successfully creates an instance with valid arguments.
     */
    @Test
    void constructor_Success_WithValidArguments() {
        // Act
        DroneAssignment assignment = new DroneAssignment(mockDroneType, mockDroneModel, mockShowProposalFigure);

        // Assert
        assertNotNull(assignment);
        assertEquals(mockDroneType, assignment.getFigureDroneType());
        assertEquals(mockDroneModel, assignment.getAssignedShowDroneModel());
        assertEquals(mockShowProposalFigure, assignment.getShowProposalFigure());
    }

    /**
     * Test constructor precondition: figureDroneType cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullDroneType() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new DroneAssignment(null, mockDroneModel, mockShowProposalFigure);
        });
        assertEquals("Figure drone type cannot be null for assignment.", exception.getMessage());
    }

    /**
     * Test constructor precondition: assignedShowDroneModel cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullDroneModel() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new DroneAssignment(mockDroneType, null, mockShowProposalFigure);
        });
        assertEquals("Assigned show drone model cannot be null for assignment.", exception.getMessage());
    }

    /**
     * Test constructor precondition: showProposalFigure cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullShowProposalFigure() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new DroneAssignment(mockDroneType, mockDroneModel, null);
        });
        assertEquals("ShowProposalFigure cannot be null for assignment.", exception.getMessage());
    }
}
