package com.shodrone.ShowProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.showProposalManagement.application.ConfigureProposalDronesService;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConfigureProposalDronesServiceTest {

    private AuthorizationService authz;
    private ShowProposalRepository proposalRepo;
    private DroneModelRepository droneModelRepo;
    private DroneRepository droneRepo;
    private ConfigureProposalDronesService service;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        proposalRepo = mock(ShowProposalRepository.class);
        droneModelRepo = mock(DroneModelRepository.class);
        droneRepo = mock(DroneRepository.class);
        service = new ConfigureProposalDronesService(authz, proposalRepo, droneModelRepo, droneRepo);
    }

    @Test
    void testConfigureDroneModel_Success() {
        Long proposalId = 1L, modelId = 2L;
        int qty = 3;
        ShowProposal proposal = mock(ShowProposal.class);
        DroneModel model = mock(DroneModel.class);

        when(proposalRepo.ofIdentity(proposalId)).thenReturn(Optional.of(proposal));
        when(droneModelRepo.findById(modelId)).thenReturn(Optional.of(model));
        when(droneRepo.countByModelAndStatus(model, DroneStatus.ACTIVATED)).thenReturn(5L);

        service.configureDroneModel(proposalId, modelId, qty);

        verify(authz).ensureAuthenticatedUserHasAnyOf(
                ShodroneRoles.POWER_USER, ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.ADMIN);
        verify(proposal).configureDroneModel(model, qty);
        verify(proposalRepo).save(proposal);
    }

    @Test
    void testConfigureDroneModel_ProposalNotFound() {
        when(proposalRepo.ofIdentity(1L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.configureDroneModel(1L, 2L, 1));
        assertTrue(ex.getMessage().contains("Proposal not found"));
    }

    @Test
    void testConfigureDroneModel_DroneModelNotFound() {
        ShowProposal proposal = mock(ShowProposal.class);
        when(proposalRepo.ofIdentity(1L)).thenReturn(Optional.of(proposal));
        when(droneModelRepo.findById(2L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.configureDroneModel(1L, 2L, 1));
        assertTrue(ex.getMessage().contains("Drone model not found"));
    }

    @Test
    void testConfigureDroneModel_QuantityExceedsAvailable() {
        ShowProposal proposal = mock(ShowProposal.class);
        DroneModel model = mock(DroneModel.class);

        when(proposalRepo.ofIdentity(1L)).thenReturn(Optional.of(proposal));
        when(droneModelRepo.findById(2L)).thenReturn(Optional.of(model));
        when(droneRepo.countByModelAndStatus(model, DroneStatus.ACTIVATED)).thenReturn(2L);

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                service.configureDroneModel(1L, 2L, 5));
        assertTrue(ex.getMessage().contains("exceeds available inventory"));
    }
}