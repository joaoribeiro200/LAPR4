package com.shodrone.showProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.application.ApplicationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import com.shodrone.usermanagement.domain.ShodroneRoles;

/**
 * Application service for configuring drone models in a show proposal.
 * Handles authorization, inventory validation, and updates the proposal.
 */
@ApplicationService
public class ConfigureProposalDronesService {
    private final AuthorizationService authz;
    private final ShowProposalRepository proposalRepo;
    private final DroneModelRepository droneModelRepo;
    private final DroneRepository droneRepo;

    public ConfigureProposalDronesService(
            AuthorizationService authz,
            ShowProposalRepository proposalRepo,
            DroneModelRepository droneModelRepo,
            DroneRepository droneRepo) {
        this.authz = authz;
        this.proposalRepo = proposalRepo;
        this.droneModelRepo = droneModelRepo;
        this.droneRepo = droneRepo;
    }

    /**
     * Configures a drone model for a given show proposal.
     * Validates user roles, proposal existence, drone model existence, and inventory.
     *
     * @param proposalId   The ID of the show proposal.
     * @param droneModelId The ID of the drone model to configure.
     * @param quantity     The desired quantity for this drone model.
     * @throws IllegalArgumentException if the proposal or drone model is not found,
     *                                  or if the requested quantity exceeds available inventory.
     */
    public void configureDroneModel(Long proposalId, Long droneModelId, int quantity) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.ADMIN);

        ShowProposal proposal = proposalRepo.ofIdentity(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        DroneModel droneModel = droneModelRepo.findById(droneModelId)
                .orElseThrow(() -> new IllegalArgumentException("Drone model not found"));

        long available = droneRepo.countByModelAndStatus(droneModel, DroneStatus.ACTIVATED);
        if (quantity > available) {
            throw new IllegalArgumentException("Requested quantity (" + quantity + ") exceeds available inventory (" + available + ")");
        }

        proposal.configureDroneModel(droneModel, quantity);
        proposalRepo.save(proposal);
    }
}