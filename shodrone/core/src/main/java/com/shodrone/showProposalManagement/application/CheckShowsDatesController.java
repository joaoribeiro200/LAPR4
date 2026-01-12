package com.shodrone.showProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.dto.ShowScheduleDTO;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.ApplicationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Application service for checking scheduled shows dates for the authenticated customer.
 * This controller allows customer representatives to view their scheduled shows.
 */
@ApplicationService
public class CheckShowsDatesController {

    private final AuthorizationService authz;
    private final CustomerRepository customerRepository;
    private final ShowProposalRepository showProposalRepository;

    public CheckShowsDatesController() {
        this.authz = AuthzRegistry.authorizationService();
        this.customerRepository = PersistenceContext.repositories().customers();
        this.showProposalRepository = PersistenceContext.repositories().showProposals();
    }

    /**
     * Retrieves scheduled shows for the authenticated customer representative.
     * Only shows accepted proposals that represent scheduled shows.
     * 
     * @return List of ShowScheduleDTO objects representing scheduled shows
     */
    public List<ShowScheduleDTO> getCustomerScheduledShows() {
        // Ensure user has REPRESENTATIVE role
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.REPRESENTATIVE);
        
        // Get current authenticated user
        SystemUser currentUser = authz.session().get().authenticatedUser();
        
        // Find the customer associated with this representative
        Customer foundCustomer = null;
        for (Customer customer : customerRepository.findAll()) {
            for (CustomerRepresentative rep : customer.representatives()) {
                if (rep.systemUser().equals(currentUser)) {
                    foundCustomer = customer;
                    break;
                }
            }
            if (foundCustomer != null) break;
        }
        
        if (foundCustomer == null) {
            return new ArrayList<>();
        }
        
        // Find accepted proposals for this customer (these represent scheduled shows)
        List<ShowProposal> acceptedProposals = showProposalRepository.findByVatCostumerAndStatus(
            foundCustomer.vatNumber(), 
            ProposalStatus.SCHEDULED
        );
        
        // Convert to DTOs and sort by date
        List<ShowScheduleDTO> scheduledShows = new ArrayList<>();
        for (ShowProposal proposal : acceptedProposals) {
            ShowRequest originatingRequest = proposal.originatingShowRequest();
            if (originatingRequest != null) {
                ShowScheduleDTO dto = new ShowScheduleDTO(
                    proposal.getId(),
                    originatingRequest.getDate(),
                    originatingRequest.getTime(),
                    originatingRequest.getLocation(),
                    originatingRequest.getDuration(),
                    proposal.getTotalNumberOfDrones(),
                    proposal.getStatus().name()
                );
                scheduledShows.add(dto);
            }
        }
        
        // Sort by date and time
        scheduledShows.sort(Comparator.comparing(ShowScheduleDTO::getDate)
                                     .thenComparing(ShowScheduleDTO::getTime));
        
        return scheduledShows;
    }
}
