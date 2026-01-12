package com.shodrone.showProposalManagement.application;

import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

public class AddVideoToShowController {
    private final AuthorizationService authz;
    private final ShowProposalRepository repo;

    public AddVideoToShowController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repo = PersistenceContext.repositories().showProposals();
    }

    public AddVideoToShowController(AuthorizationService authz, ShowProposalRepository repo) {
        this.authz = authz;
        this.repo = repo;
    }

    public void addVideoToShowProposal(Long proposalId, String link) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        ShowProposal proposal = repo.ofIdentity(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Show Proposal not found."));
        proposal.setSimulationVideoLink(link);
        repo.save(proposal);
    }
}