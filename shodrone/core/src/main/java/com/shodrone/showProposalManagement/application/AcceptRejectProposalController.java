package com.shodrone.showProposalManagement.application;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.List;

public class AcceptRejectProposalController {
    private final CustomerRepresentativeRepository representativeRepo;
    private final ShowProposalRepository proposalRepo;
    private final AuthorizationService authz;

    public AcceptRejectProposalController(final CustomerRepresentativeRepository representativeRepo,
                                          final ShowProposalRepository proposalRepo,
                                          final AuthorizationService authz) {
        this.representativeRepo = representativeRepo;
        this.proposalRepo = proposalRepo;
        this.authz = authz;
    }

    public List<ShowProposal> listPendingProposals() {
        CustomerRepresentative rep = getAuthenticatedRepresentative();
        Customer customer = rep.customer();
        return proposalRepo.findByVatCostumerAndStatus(customer.identity(), ProposalStatus.SENT_TO_CUSTOMER);
    }

    public void acceptProposal(ShowProposal proposal, String feedback) {
        CustomerRepresentative rep = getAuthenticatedRepresentative();
        validateRepresentativeOwnership(proposal, rep);

        String emailReference = String.valueOf(rep.systemUser().email());
        proposal.markAsAcceptedByCustomer(feedback, emailReference);
        proposalRepo.save(proposal);
    }

    public void rejectProposal(ShowProposal proposal, String feedback) {
        CustomerRepresentative rep = getAuthenticatedRepresentative();
        validateRepresentativeOwnership(proposal, rep);

        String emailReference = String.valueOf(rep.systemUser().email());
        proposal.markAsRejectedByCustomer(feedback, emailReference);
        proposalRepo.save(proposal);
    }

    private CustomerRepresentative getAuthenticatedRepresentative() {
        SystemUser currentUser = authz.session().get().authenticatedUser();
        return representativeRepo.findBySystemUser(currentUser)
                .orElseThrow(() -> new IllegalStateException("Representative not found."));
    }

    private void validateRepresentativeOwnership(ShowProposal proposal, CustomerRepresentative rep) {
        if (!proposal.originatingShowRequest().getVatCostumer().equals(rep.customer().identity())) {
            throw new IllegalArgumentException("This representative cannot act on this proposal.");
        }
    }
}
