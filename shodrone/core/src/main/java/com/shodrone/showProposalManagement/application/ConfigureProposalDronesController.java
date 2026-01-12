package com.shodrone.showProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for configuring drone models in a show proposal.
 * Handles retrieval of modifiable proposals and available drone models.
 */
public class ConfigureProposalDronesController {

    private final ConfigureProposalDronesService service;
    private final ShowProposalRepository proposalRepo;
    private final DroneModelRepository droneModelRepo;
    private final DroneRepository droneRepo;

    public ConfigureProposalDronesController() {
        this.proposalRepo = PersistenceContext.repositories().showProposals();
        this.droneModelRepo = PersistenceContext.repositories().droneModels();
        this.droneRepo = PersistenceContext.repositories().drones();
        this.service = new ConfigureProposalDronesService(
                AuthzRegistry.authorizationService(),
                proposalRepo,
                droneModelRepo,
                droneRepo
        );
    }

    //Used for testing purposes
    public ConfigureProposalDronesController(
            ConfigureProposalDronesService service,
            ShowProposalRepository proposalRepo,
            DroneModelRepository droneModelRepo,
            DroneRepository droneRepo) {
        this.service = service;
        this.proposalRepo = proposalRepo;
        this.droneModelRepo = droneModelRepo;
        this.droneRepo = droneRepo;
    }

    /**
     * Returns all show proposals in DRAFT status.
     */
    public List<ShowProposal> getModifiableShowProposals() {
        List<ShowProposal> proposals = proposalRepo.findByStatus(ProposalStatus.DRAFT);
        proposals.forEach(p -> {
            p.getProposedDroneModels().size();
            if (p.getOriginatingShowRequest() != null) {
                p.getOriginatingShowRequest().getId();
            }
        });
        return proposals;
    }

    /**
     * Returns all drone models that have at least one activated drone in inventory.
     */
    public List<DroneModel> getAvailableDroneModels() {
        List<DroneModel> allModels = new java.util.ArrayList<>();
        droneModelRepo.findAll().forEach(allModels::add);

        return allModels.stream()
                .filter(model -> droneRepo.countByModelAndStatus(model, DroneStatus.ACTIVATED) > 0)
                .collect(Collectors.toList());
    }

    /**
     * Returns the available quantity for a given drone model.
     */
    public int getAvailableQuantityForModel(Long droneModelId) {
        DroneModel model = droneModelRepo.findById(droneModelId)
                .orElseThrow(() -> new IllegalArgumentException("Drone model not found"));
        return (int) droneRepo.countByModelAndStatus(model, DroneStatus.ACTIVATED);
    }

    /**
     * Configures the quantity of a drone model in a proposal.
     */
    public void configureDroneModel(Long proposalId, Long droneModelId, int quantity) {
        service.configureDroneModel(proposalId, droneModelId, quantity);
    }
}