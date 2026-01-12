package com.shodrone.bootstrapers.demo;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.CreateShowProposalController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

import java.util.ArrayList;
import java.util.List;

public class ShowProposalBootstrapper implements Action {
    
    private static final Logger LOGGER = LogManager.getLogger(ShowProposalBootstrapper.class);
    
    private final CreateShowProposalController createController;
    private final ShowRequestRepository showRequestRepository;
    private final ShowProposalRepository showProposalRepository;
    
    public ShowProposalBootstrapper() {
        this.createController = new CreateShowProposalController();
        this.showRequestRepository = PersistenceContext.repositories().showRequests();
        this.showProposalRepository = PersistenceContext.repositories().showProposals();
    }
    
    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Show Proposals...");
        
        try {
            // Get available show requests
            List<ShowRequest> availableRequests = new ArrayList<>();
            for (ShowRequest request : showRequestRepository.findAll()) {
                // Check if this request already has a proposal
                if (showProposalRepository.findByOriginatingShowRequest_Id(request.getId()).isEmpty()) {
                    availableRequests.add(request);
                }
            }
            
            if (availableRequests.isEmpty()) {
                LOGGER.warn("No available show requests found to create proposals for.");
                return true;
            }
            
            // Create proposals with different statuses for variety
            int proposalCount = 0;
            
            for (ShowRequest request : availableRequests) {
                if (proposalCount >= 6) break; // Limit to 6 proposals for demo
                
                int droneCount = calculateDroneCountForRequest(request);
                ShowProposal proposal = createProposalForRequest(request, droneCount);
                
                if (proposal != null) {
                    // Set different statuses for demonstration
                    setProposalStatusBasedOnIndex(proposal, proposalCount);
                    proposalCount++;
                }
            }
            
            LOGGER.info("Show Proposal bootstrapping complete. Created {} proposals.", proposalCount);
            return true;
            
        } catch (Exception e) {
            LOGGER.error("Failed to bootstrap Show Proposals: {} ({})", e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
            return false;
        }
    }
    
    private ShowProposal createProposalForRequest(ShowRequest request, int droneCount) {
        try {
            LOGGER.debug("Creating Show Proposal for request ID: {} with {} drones", request.getId(), droneCount);
            
            ShowProposalDTO dto = new ShowProposalDTO();
            dto.setOriginatingShowRequestId(request.getId());
            dto.setTotalNumberOfDrones(droneCount);
            
            ShowProposal proposal = createController.createShowProposal(dto);
            
            LOGGER.info("Successfully created Show Proposal ID: {} for request: '{}'", 
                       proposal.getId(), request.getProposal());
            return proposal;
            
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Skipping Show Proposal creation for request ID {}: {} ({})",
                    request.getId(), e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        } catch (IllegalStateException e) {
            LOGGER.warn("Show Proposal already exists for request ID {}: {} ({})",
                    request.getId(), e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        } catch (IntegrityViolationException | ConcurrencyException | TransactionSystemException e) {
            LOGGER.warn("Persistence error while creating Show Proposal for request ID {}. Assuming already exists or other issue ({}: {})",
                    request.getId(), e.getClass().getSimpleName(), e.getMessage());
            LOGGER.trace(e);
        } catch (Exception e) {
            LOGGER.error("Failed to create Show Proposal for request ID {} due to an unexpected error: {} ({})",
                    request.getId(), e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        }
        return null;
    }
    
    private int calculateDroneCountForRequest(ShowRequest request) {
        // Calculate drone count based on duration and type of event
        long duration = request.getDuration();
        
        if (duration <= 30) {
            return 15; // Small show
        } else if (duration <= 60) {
            return 25; // Medium show
        } else if (duration <= 90) {
            return 40; // Large show
        } else {
            return 50; // Extra large show
        }
    }
    
    private void setProposalStatusBasedOnIndex(ShowProposal proposal, int index) {
        try {
            switch (index % 6) {
                case 0:
                    // Leave as DRAFT (default status)
                    LOGGER.debug("Proposal ID {} left in DRAFT status", proposal.getId());
                    break;
                case 1:
                    // Send to customer
                    proposal.sendToCustomer();
                    showProposalRepository.save(proposal);
                    LOGGER.debug("Proposal ID {} set to SENT_TO_CUSTOMER status", proposal.getId());
                    break;
                case 2:
                    // Send to customer, then mark as accepted by customer
                    proposal.sendToCustomer();
                    proposal.markAsAcceptedByCustomer("Great proposal! We approve this design.", "customer@acme.com");
                    showProposalRepository.save(proposal);
                    LOGGER.debug("Proposal ID {} set to ACCEPTED_BY_CUSTOMER status", proposal.getId());
                    break;
                case 3:
                    // Send to customer, then mark as rejected by customer
                    proposal.sendToCustomer();
                    proposal.markAsRejectedByCustomer("We need some adjustments to the timing and number of drones.", "customer@globallogistics.com");
                    showProposalRepository.save(proposal);
                    LOGGER.debug("Proposal ID {} set to REJECTED_BY_CUSTOMER status", proposal.getId());
                    break;
                case 4:
                    // Complete workflow: send -> accept by customer -> accept by CRM (scheduled)
                    proposal.sendToCustomer();
                    proposal.markAsAcceptedByCustomer("Perfect! This is exactly what we envisioned.", "customer@acme.com");
                    proposal.markAsAccepted();
                    showProposalRepository.save(proposal);
                    LOGGER.debug("Proposal ID {} set to SCHEDULED status", proposal.getId());
                    break;
                case 5:
                    // Send to customer, reject, then respond and resend
                    proposal.sendToCustomer();
                    proposal.markAsRejectedByCustomer("Could we have more colorful effects?", "customer@globallogistics.com");
                    proposal.respondAndResendToCustomer("We have updated the proposal with vibrant LED effects and additional color patterns. Please review the enhanced design.");
                    showProposalRepository.save(proposal);
                    LOGGER.debug("Proposal ID {} responded to and resent to customer", proposal.getId());
                    break;
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to set status for proposal ID {}: {} ({})", 
                       proposal.getId(), e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        }
    }
}
