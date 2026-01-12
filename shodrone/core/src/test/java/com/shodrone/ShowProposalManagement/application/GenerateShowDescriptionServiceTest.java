package com.shodrone.ShowProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.Address;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.application.GenerateShowDescriptionController;
import com.shodrone.showProposalManagement.application.GenerateShowDescriptionService;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GenerateShowDescriptionServiceTest {

    @Mock
    private ShowProposalRepository proposalRepo;

    @Mock
    private CustomerRepository customerRepo;

    @Mock
    private AuthorizationService authz;

    private GenerateShowDescriptionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new GenerateShowDescriptionService(authz, proposalRepo, customerRepo);
    }

    @Test
    void generateShowDescription_ProposalNotFound() {
        // Arrange
        Long proposalId = 1L;
        when(proposalRepo.ofIdentity(proposalId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.generateShowDescription(proposalId));
    }

    @Test
    void generateShowDescription_CustomerNotFound() {
        // Arrange
        Long proposalId = 1L;
        ShowProposal proposal = mockShowProposal(proposalId);
        ShowRequest request = mockShowRequest();

        when(proposalRepo.ofIdentity(proposalId)).thenReturn(Optional.of(proposal));
        when(proposal.getOriginatingShowRequest()).thenReturn(request);
        when(customerRepo.findByVATNumber(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.generateShowDescription(proposalId));
    }

    private ShowProposal mockShowProposal(Long id) {
        ShowProposal proposal = mock(ShowProposal.class);
        when(proposal.getId()).thenReturn(id);
        when(proposal.getSimulationVideoLink()).thenReturn("http://example.com/video");

        List<ProposedDroneConfiguration> droneConfigs = new ArrayList<>();
        DroneModel model = mock(DroneModel.class);
        when(model.getModelName()).thenReturn("Test Model");
        droneConfigs.add(new ProposedDroneConfiguration(proposal, model, 5));
        when(proposal.getProposedDroneModels()).thenReturn(droneConfigs);

        List<ShowProposalFigure> figures = new ArrayList<>();
        ShowProposalFigure spf = mock(ShowProposalFigure.class);
        Figure figure = mock(Figure.class);
        when(figure.getDescription()).thenReturn("Test Figure");
        when(spf.getFigure()).thenReturn(figure);
        figures.add(spf);
        when(proposal.getConfiguredFigures()).thenReturn(figures);

        return proposal;
    }

    private Customer mockCustomer() {
        Customer customer = mock(Customer.class);
        when(customer.name()).thenReturn("Test Company");
        when(customer.vatNumber()).thenReturn(VATNumber.valueOf("123456789"));
        when(customer.address()).thenReturn(Address.valueOf("Test Street"));
        return customer;
    }

    private ShowRequest mockShowRequest() {
        ShowRequest request = mock(ShowRequest.class);
        when(request.getLocation()).thenReturn("Test Location");
        when(request.getDate()).thenReturn("2024-03-20");
        when(request.getTime()).thenReturn("20:00");
        when(request.getDuration()).thenReturn(60L);
        when(request.getVatCostumer()).thenReturn(VATNumber.valueOf("123456789"));
        return request;
    }
}