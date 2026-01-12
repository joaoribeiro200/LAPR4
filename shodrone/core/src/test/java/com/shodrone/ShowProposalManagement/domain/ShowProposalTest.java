package com.shodrone.ShowProposalManagement.domain;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ShowProposalTest {

    private ShowRequest showRequest;

    @BeforeEach
    void setUp() {
        showRequest = Mockito.mock(ShowRequest.class);
    }

    @Test
    void testCreateShowProposal_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 10);
        assertEquals(showRequest, proposal.getOriginatingShowRequest());
        assertEquals(10, proposal.getTotalNumberOfDrones());
        assertEquals(ProposalStatus.DRAFT, proposal.getStatus());
        assertNotNull(proposal.getCreatedAt());
        assertNotNull(proposal.getUpdatedAt());
    }

    @Test
    void testCreateShowProposal_NullShowRequest() {
        assertThrows(IllegalArgumentException.class, () -> new ShowProposal(null, 5));
    }

    @Test
    void testSetTemplate() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        ProposalTemplate template = Mockito.mock(ProposalTemplate.class);
        proposal.setTemplate(template);
        assertEquals(template, proposal.getTemplate());
    }

    @Test
    void testAddProposedDroneModel_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        DroneModel droneModel = Mockito.mock(DroneModel.class);
        proposal.addProposedDroneModel(droneModel, 3);
        assertEquals(1, proposal.getProposedDroneModels().size());
        assertEquals(3, proposal.getProposedDroneModels().get(0).getQuantity());
    }

    @Test
    void testAddProposedDroneModel_InvalidQuantity() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        DroneModel droneModel = Mockito.mock(DroneModel.class);
        assertThrows(IllegalArgumentException.class, () -> proposal.addProposedDroneModel(droneModel, 0));
    }

    @Test
    void testSetSimulationVideoLink() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        proposal.setSimulationVideoLink("http://video.com");
        assertEquals("http://video.com", proposal.getSimulationVideoLink());
    }

    @Test
    void testSendToCustomer_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        proposal.sendToCustomer();
        assertEquals(ProposalStatus.SENT_TO_CUSTOMER, proposal.getStatus());
    }

    @Test
    void testSendToCustomer_InvalidStatus() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        proposal.sendToCustomer();
        assertThrows(IllegalStateException.class, proposal::sendToCustomer);
    }

    @Test
    void testMarkAsAccepted_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        proposal.sendToCustomer();
        proposal.markAsAcceptedByCustomer("Test feedback", "test@email.com");
        proposal.markAsAccepted();
        assertEquals(ProposalStatus.SCHEDULED, proposal.getStatus());
    }

    @Test
    void testMarkAsAccepted_InvalidStatus() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        assertThrows(IllegalStateException.class, () -> proposal.markAsAccepted());
    }

    @Test
    void testAddConfiguredFigure_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 10);

        Figure figure = Mockito.mock(Figure.class);
        DroneType droneType = Mockito.mock(DroneType.class);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        Set<DroneType> droneTypes = Collections.singleton(droneType);
        Mockito.when(figure.isActive()).thenReturn(true);
        Mockito.when(figure.getRequiredDroneTypes()).thenReturn(droneTypes);
        Mockito.when(droneType.getName()).thenReturn("TypeA");
        Mockito.when(figure.identity()).thenReturn(1L);
        Mockito.when(figure.getDescription()).thenReturn("Test Figure");

        Map<DroneType, DroneModel> assignments = new HashMap<>();
        assignments.put(droneType, droneModel);

        proposal.addConfiguredFigure(figure, assignments);

        assertEquals(1, proposal.getConfiguredFigures().size());
        assertEquals(figure, proposal.getConfiguredFigures().get(0).getFigure());
    }

    @Test
    void testAddConfiguredFigure_InactiveFigure_Throws() {
        ShowProposal proposal = new ShowProposal(showRequest, 10);

        Figure figure = Mockito.mock(Figure.class);
        Mockito.when(figure.isActive()).thenReturn(false);
        Mockito.when(figure.identity()).thenReturn(1L);

        Map<DroneType, DroneModel> assignments = new HashMap<>();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> proposal.addConfiguredFigure(figure, assignments));
        assertTrue(ex.getMessage().contains("inactive figure"));
    }

    @Test
    void testConfigureDroneModel_Success() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        proposal.configureDroneModel(droneModel, 3);

        assertEquals(1, proposal.getProposedDroneModels().size());
        assertEquals(droneModel, proposal.getProposedDroneModels().get(0).getDroneModel());
        assertEquals(3, proposal.getProposedDroneModels().get(0).getQuantity());
    }

    @Test
    void testConfigureDroneModel_ExceedsTotal_Throws() {
        ShowProposal proposal = new ShowProposal(showRequest, 2);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> proposal.configureDroneModel(droneModel, 3));
        assertTrue(ex.getMessage().contains("exceeds the maximum allowed"));
    }

    @Test
    void testConfigureDroneModel_RemoveModel() {
        ShowProposal proposal = new ShowProposal(showRequest, 5);
        DroneModel droneModel = Mockito.mock(DroneModel.class);

        proposal.configureDroneModel(droneModel, 3);
        assertEquals(1, proposal.getProposedDroneModels().size());

        // Remove (quantity <= 0)
        proposal.configureDroneModel(droneModel, 0);
        assertEquals(0, proposal.getProposedDroneModels().size());
    }
}