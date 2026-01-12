package com.shodrone.ShowProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.showProposalManagement.application.AddFigureToShowProposalController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test class for AddFigureToShowProposalController.
 * This class focuses on testing the logic for US312: Add figures to a proposal.
 *
 * NOTE: This test class uses Mockito's static mocking feature (`mockStatic`) to handle
 * dependencies that are obtained from static registries (AuthzRegistry, PersistenceContext).
 * This is necessary to isolate the controller for unit testing.
 */
class AddFigureToShowProposalControllerTest {

    // Mocks for all external dependencies
    @Mock
    private AuthorizationService authz;
    @Mock
    private ShowProposalRepository proposalRepo;
    @Mock
    private FigureRepository figureRepo;
    @Mock
    private DroneModelRepository droneModelRepo;

    // A mock for the repository factory, which is returned by PersistenceContext
    @Mock
    private RepositoryFactory repositoryFactory;

    // The System Under Test (SUT) - will be instantiated within each test
    private AddFigureToShowProposalController controller;

    @BeforeEach
    void setUp() {
        // Initializes all fields annotated with @Mock
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Test getModifiableShowProposals returns only proposals with DRAFT status.
     */
    @Test
    void getModifiableShowProposals_ShouldReturnOnlyDraftProposals() {
        // Arrange: Use try-with-resources to manage the lifecycle of static mocks
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

            // 1. Configure static mocks to return our mock objects
            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);

            // 2. Configure the repository factory to return our mock repositories
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

            // 3. Instantiate the controller *after* static mocks are configured
            controller = new AddFigureToShowProposalController();

            // 4. Arrange test-specific mock data
            ShowProposal mockDraftProposal = mock(ShowProposal.class);
            when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
            ShowProposal mockSentProposal = mock(ShowProposal.class);
            when(mockSentProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);

            List<ShowProposal> allProposals = Arrays.asList(mockDraftProposal, mockSentProposal);
            when(proposalRepo.findAll()).thenReturn(allProposals);

            // Act
            List<ShowProposal> result = controller.getModifiableShowProposals();

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size(), "Should only return one proposal");
            assertEquals(mockDraftProposal, result.get(0), "The returned proposal should be the DRAFT one");
            verify(authz, times(1)).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        }
    }

    /**
     * Test addFigureToProposal successfully adds a figure to a proposal.
     */
    @Test
    void addFigureToProposal_Success() {
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

            controller = new AddFigureToShowProposalController();

            Long proposalId = 1L;
            Long figureId = 10L;
            Long droneTypeId = 100L;
            Long droneModelId = 1000L;

            Map<Long, Long> droneAssignments = Collections.singletonMap(droneTypeId, droneModelId);

            ShowProposal mockDraftProposal = mock(ShowProposal.class);
            when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
            Figure mockActiveFigure = mock(Figure.class);
            when(mockActiveFigure.isActive()).thenReturn(true);
            DroneType mockDroneType1 = mock(DroneType.class);
            DroneModel mockDroneModel1 = mock(DroneModel.class);
            Set<DroneType> requiredTypes = Collections.singleton(mockDroneType1);

            when(proposalRepo.ofIdentity(proposalId)).thenReturn(Optional.of(mockDraftProposal));
            when(figureRepo.ofIdentity(figureId)).thenReturn(Optional.of(mockActiveFigure));
            when(mockActiveFigure.getRequiredDroneTypes()).thenReturn(requiredTypes);
            when(mockDroneType1.identity()).thenReturn(droneTypeId);
            when(droneModelRepo.ofIdentity(droneModelId)).thenReturn(Optional.of(mockDroneModel1));
            when(proposalRepo.save(any(ShowProposal.class))).thenReturn(mockDraftProposal);

            // Act
            ShowProposal result = controller.addFigureToProposal(proposalId, figureId, droneAssignments);

            // Assert
            assertNotNull(result);
            verify(mockDraftProposal, times(1)).addConfiguredFigure(eq(mockActiveFigure), anyMap());
            verify(proposalRepo, times(1)).save(mockDraftProposal);
        }
    }

    /**
     * Test addFigureToProposal throws IllegalStateException if the proposal is not in DRAFT status.
     */
    @Test
    void addFigureToProposal_ThrowsException_WhenProposalNotModifiable() {
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

            controller = new AddFigureToShowProposalController();

            ShowProposal mockSentProposal = mock(ShowProposal.class);
            when(mockSentProposal.getStatus()).thenReturn(ProposalStatus.SENT_TO_CUSTOMER);
            Figure mockActiveFigure = mock(Figure.class);
            when(mockActiveFigure.isActive()).thenReturn(true);
            when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockSentProposal));
            when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockActiveFigure));

            // Act & Assert
            IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
                controller.addFigureToProposal(2L, 10L, Collections.emptyMap());
            });
            assertEquals("Proposal is not modifiable.", exception.getMessage());
        }
    }

    /**
     * Test addFigureToProposal throws IllegalStateException if the figure is not active.
     */
    @Test
    void addFigureToProposal_ThrowsException_WhenFigureIsNotActive() {
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);

            controller = new AddFigureToShowProposalController();

            ShowProposal mockDraftProposal = mock(ShowProposal.class);
            when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
            Figure mockInactiveFigure = mock(Figure.class);
            when(mockInactiveFigure.isActive()).thenReturn(false);
            when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockDraftProposal));
            when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockInactiveFigure));

            // Act & Assert
            IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
                controller.addFigureToProposal(1L, 11L, Collections.emptyMap());
            });
            assertEquals("Figure is not active.", exception.getMessage());
        }
    }

    /**
     * Test addFigureToProposal throws IllegalArgumentException if the proposal is not found.
     */
    @Test
    void addFigureToProposal_ThrowsException_WhenProposalNotFound() {
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {
            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);
            controller = new AddFigureToShowProposalController();

            when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                controller.addFigureToProposal(99L, 10L, Collections.emptyMap());
            });
        }
    }

    /**
     * Test addFigureToProposal throws IllegalArgumentException if the figure is not found.
     */
    @Test
    void addFigureToProposal_ThrowsException_WhenFigureNotFound() {
        try (MockedStatic<AuthzRegistry> mockedAuthz = mockStatic(AuthzRegistry.class);
             MockedStatic<PersistenceContext> mockedPersistence = mockStatic(PersistenceContext.class)) {

            mockedAuthz.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedPersistence.when(PersistenceContext::repositories).thenReturn(repositoryFactory);
            when(repositoryFactory.showProposals()).thenReturn(proposalRepo);
            when(repositoryFactory.figures()).thenReturn(figureRepo);
            when(repositoryFactory.droneModels()).thenReturn(droneModelRepo);
            controller = new AddFigureToShowProposalController();

            ShowProposal mockDraftProposal = mock(ShowProposal.class);
            when(mockDraftProposal.getStatus()).thenReturn(ProposalStatus.DRAFT);
            when(proposalRepo.ofIdentity(anyLong())).thenReturn(Optional.of(mockDraftProposal));
            when(figureRepo.ofIdentity(anyLong())).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                controller.addFigureToProposal(1L, 99L, Collections.emptyMap());
            });
        }
    }
}
