package com.shodrone.ShowProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.showProposalManagement.application.ConfigureProposalDronesController;
import com.shodrone.showProposalManagement.application.ConfigureProposalDronesService;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigureProposalDronesControllerTest {

    private ConfigureProposalDronesService service;
    private ShowProposalRepository proposalRepo;
    private DroneModelRepository droneModelRepo;
    private DroneRepository droneRepo;
    private ConfigureProposalDronesController controller;

    @BeforeEach
    void setUp() {
        service = mock(ConfigureProposalDronesService.class);
        proposalRepo = mock(ShowProposalRepository.class);
        droneModelRepo = mock(DroneModelRepository.class);
        droneRepo = mock(DroneRepository.class);

        // Construtor alternativo para testes
        controller = new ConfigureProposalDronesController(service, proposalRepo, droneModelRepo, droneRepo);
    }

    @Test
    void testGetModifiableShowProposals() {
        ShowProposal proposal = mock(ShowProposal.class);
        when(proposalRepo.findByStatus(ProposalStatus.DRAFT)).thenReturn(List.of(proposal));
        when(proposal.getProposedDroneModels()).thenReturn(List.of());
        when(proposal.getOriginatingShowRequest()).thenReturn(null);

        List<ShowProposal> result = controller.getModifiableShowProposals();

        assertEquals(1, result.size());
        verify(proposalRepo).findByStatus(ProposalStatus.DRAFT);
    }

    @Test
    void testGetAvailableDroneModels() {
        DroneModel model1 = mock(DroneModel.class);
        DroneModel model2 = mock(DroneModel.class);

        when(droneModelRepo.findAll()).thenReturn(List.of(model1, model2));
        when(droneRepo.countByModelAndStatus(model1, DroneStatus.ACTIVATED)).thenReturn(2L);
        when(droneRepo.countByModelAndStatus(model2, DroneStatus.ACTIVATED)).thenReturn(0L);

        List<DroneModel> result = controller.getAvailableDroneModels();

        assertEquals(1, result.size());
        assertTrue(result.contains(model1));
        assertFalse(result.contains(model2));
    }

    @Test
    void testGetAvailableQuantityForModel_Success() {
        DroneModel model = mock(DroneModel.class);
        when(droneModelRepo.findById(1L)).thenReturn(Optional.of(model));
        when(droneRepo.countByModelAndStatus(model, DroneStatus.ACTIVATED)).thenReturn(5L);

        int qty = controller.getAvailableQuantityForModel(1L);

        assertEquals(5, qty);
    }

    @Test
    void testGetAvailableQuantityForModel_NotFound() {
        when(droneModelRepo.findById(2L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                controller.getAvailableQuantityForModel(2L));
        assertTrue(ex.getMessage().contains("Drone model not found"));
    }

    @Test
    void testConfigureDroneModel_DelegatesToService() {
        controller.configureDroneModel(1L, 2L, 3);

        verify(service).configureDroneModel(1L, 2L, 3);
    }
}