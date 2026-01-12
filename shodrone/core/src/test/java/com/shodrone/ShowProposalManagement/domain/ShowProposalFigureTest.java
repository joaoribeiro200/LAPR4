package com.shodrone.ShowProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.domain.DroneAssignment;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Test class for the ShowProposalFigure domain entity.
 * It ensures the entity's invariants (business rules) are always met upon creation.
 */
class ShowProposalFigureTest {

    // Mocks for dependent objects
    @Mock
    private ShowProposal mockProposal;
    @Mock
    private Figure mockFigure;
    @Mock
    private DroneType mockDroneType1;
    @Mock
    private DroneType mockDroneType2;
    @Mock
    private DroneModel mockDroneModel1;
    @Mock
    private DroneModel mockDroneModel2;

    private int positionInShow;
    private Map<DroneType, DroneModel> validAssignments;
    private Set<DroneType> requiredDroneTypes;

    /**
     * Setup method to initialize mocks and test data before each test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        positionInShow = 1;

        // Setup a set of required drone types for the mock figure
        requiredDroneTypes = new HashSet<>();
        requiredDroneTypes.add(mockDroneType1);
        when(mockFigure.getRequiredDroneTypes()).thenReturn(requiredDroneTypes);
        when(mockFigure.getDescription()).thenReturn("Test Figure");

        // Setup a valid map of assignments
        validAssignments = new HashMap<>();
        validAssignments.put(mockDroneType1, mockDroneModel1);
    }

    /**
     * Test that the constructor successfully creates an instance with valid arguments.
     */
    @Test
    void constructor_Success_WithValidArguments() {
        // Act
        ShowProposalFigure showProposalFigure = new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);

        // Assert
        assertNotNull(showProposalFigure);
        assertEquals(mockProposal, showProposalFigure.getProposal());
        assertEquals(mockFigure, showProposalFigure.getFigure());
        assertEquals(positionInShow, showProposalFigure.getPositionInShow());
        assertEquals(1, showProposalFigure.getDroneAssignments().size(), "Should have one drone assignment");
        DroneAssignment assignment = showProposalFigure.getDroneAssignments().get(0);
        assertEquals(mockDroneType1, assignment.getFigureDroneType());
        assertEquals(mockDroneModel1, assignment.getAssignedShowDroneModel());
    }

    /**
     * Test that the constructor throws an exception if the assignments map is missing a required drone type.
     */
    @Test
    void constructor_ThrowsException_WhenAssignmentIsMissing() {
        // Arrange
        // Add a second required type to the figure, but not to the assignment map
        requiredDroneTypes.add(mockDroneType2);
        when(mockFigure.getRequiredDroneTypes()).thenReturn(requiredDroneTypes);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
        });
        assertTrue(exception.getMessage().contains("All required drone types for the figure must be assigned."));
    }

    /**
     * Test that the constructor throws an exception if the assignments map contains an extra, non-required drone type.
     */
    @Test
    void constructor_ThrowsException_WhenExtraAssignmentIsProvided() {
        // Arrange
        // Add an extra assignment that is not required by the figure
        validAssignments.put(mockDroneType2, mockDroneModel2);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
        });
        assertTrue(exception.getMessage().contains("Only required drone types for the figure can be assigned."));
    }

    /**
     * Test constructor precondition: proposal cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullProposal() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(null, mockFigure, positionInShow, validAssignments);
        });
    }

    /**
     * Test constructor precondition: figure cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullFigure() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, null, positionInShow, validAssignments);
        });
    }

    /**
     * Test constructor precondition: assignments map cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullAssignments() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, mockFigure, positionInShow, null);
        });
    }

    /**
     * Test constructor precondition: position must be non-negative.
     */
    @Test
    void constructor_ThrowsException_ForNegativePosition() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, mockFigure, -1, validAssignments);
        });
    }

    /**
     * Test constructor precondition: an assigned drone model cannot be null.
     */
    @Test
    void constructor_ThrowsException_ForNullDroneModelInAssignment() {
        // Arrange
        validAssignments.put(mockDroneType1, null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            new ShowProposalFigure(mockProposal, mockFigure, positionInShow, validAssignments);
        });
    }
}
