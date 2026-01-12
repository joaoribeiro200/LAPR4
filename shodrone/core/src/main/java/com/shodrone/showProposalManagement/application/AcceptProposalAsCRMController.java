package com.shodrone.showProposalManagement.application;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.validations.Preconditions;

import java.util.List;
import java.util.stream.StreamSupport;

public class AcceptProposalAsCRMController {
    private final ShowProposalRepository proposalRepo;
    private final AuthorizationService authz;

    public AcceptProposalAsCRMController(final ShowProposalRepository proposalRepo,
                                          final AuthorizationService authz) {
        this.proposalRepo = proposalRepo;
        this.authz = authz;
    }

    public List<ShowProposal> listCustomerAcceptedProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        Iterable<ShowProposal> iterable = proposalRepo.findByStatus(ProposalStatus.ACCEPTED_BY_CUSTOMER);
        return StreamSupport.stream(iterable.spliterator(), false).toList();
    }

    public List<ShowProposal> listCustomerRejectedProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        Iterable<ShowProposal> iterable = proposalRepo.findByStatus(ProposalStatus.REJECTED_BY_CUSTOMER);
        return StreamSupport.stream(iterable.spliterator(), false).toList();
    }

    public ShowProposal acceptProposal(ShowProposal proposal){
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        if (proposal.getStatus() != ProposalStatus.ACCEPTED_BY_CUSTOMER) {
            throw new IllegalStateException("Proposal must be in ACCEPTED_BY_CUSTOMER status to be finalized by CRM.");
        }
        proposal.markAsAccepted();
        return proposalRepo.save(proposal);
    }

    public ShowProposal respondAndResendProposal(ShowProposal proposal, String crmResponse) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        Preconditions.nonNull(proposal, "Proposal cannot be null.");
        Preconditions.nonEmpty(crmResponse, "CRM response cannot be empty.");

        proposal.respondAndResendToCustomer(crmResponse);
        return proposalRepo.save(proposal);
    }

    public void scheduleProposal(ShowProposal proposal) {
        if (proposal.getStatus() != ProposalStatus.ACCEPTED_BY_CUSTOMER) {
            throw new IllegalStateException("Proposal must be accepted by customer before scheduling.");
        }
        proposal.markAsAccepted();;
        proposalRepo.save(proposal);
    }
}
