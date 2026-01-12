package com.shodrone.showProposalManagement.application;

import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ListShowProposalsController {

    private final ShowProposalRepository repo = PersistenceContext.repositories().showProposals();
    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    public Iterable<ShowProposal> allShowProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        return repo.findAll();
    }

    public Iterable<ShowProposal> showDraftProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        List<ShowProposal> list = new ArrayList<>();
        for(ShowProposal showProposal : repo.findAll()){
            if(showProposal.getStatus() == ProposalStatus.DRAFT){
                list.add(showProposal);
            }
        }
        return list;

    }

    public List<ShowProposal> getModifiableProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        return repo.findByStatus(ProposalStatus.DRAFT);
    }
}
