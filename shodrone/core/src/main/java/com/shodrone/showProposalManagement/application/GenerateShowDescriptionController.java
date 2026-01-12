package com.shodrone.showProposalManagement.application;

import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@UseCaseController
public class GenerateShowDescriptionController {
    private final GenerateShowDescriptionService service;
    private final ShowProposalRepository proposalRepo;
    private final AuthorizationService authz;

    public GenerateShowDescriptionController() {
        this.authz = AuthzRegistry.authorizationService();
        this.proposalRepo = PersistenceContext.repositories().showProposals();
        this.service = new GenerateShowDescriptionService(
                authz,
                proposalRepo,
                PersistenceContext.repositories().customers()
        );
    }

    public GenerateShowDescriptionController(
            AuthorizationService authz,
            ShowProposalRepository proposalRepo,
            GenerateShowDescriptionService service) {
        this.authz = authz;
        this.proposalRepo = proposalRepo;
        this.service = service;
    }

    public List<ShowProposal> listAcceptedProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
        return StreamSupport.stream(proposalRepo.findByStatus(ProposalStatus.SCHEDULED).spliterator(), false)
                .collect(Collectors.toList());
    }

    public String generateShowDescription(Long proposalId) {
        return service.generateShowDescription(proposalId);
    }

    public void saveShowDescription(Long proposalId, String outputPath) throws IOException {
        service.saveShowDescription(proposalId, outputPath);
    }
} 