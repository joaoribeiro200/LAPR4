package com.shodrone.showProposalManagement.application;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.List;
import java.util.Optional;

/**
 * Controller for analyzing show proposals by access code.
 * Handles US370 - Analyse a proposal functionality.
 */
public class AnalyzeProposalController {
    private final ShowProposalRepository showProposalRepo;
    private final CustomerRepository customerRepo;
    private final CustomerRepresentativeRepository customerRepRepo;
    private final AuthorizationService authz;

    public AnalyzeProposalController() {
        this.authz = AuthzRegistry.authorizationService();
        this.showProposalRepo = PersistenceContext.repositories().showProposals();
        this.customerRepo = PersistenceContext.repositories().customers();
        this.customerRepRepo = PersistenceContext.repositories().customerRepresentative();
    }

    public AnalyzeProposalController(AuthorizationService authz, 
                                   ShowProposalRepository showProposalRepo, 
                                   CustomerRepository customerRepo,
                                   CustomerRepresentativeRepository customerRepRepo) {
        this.authz = authz;
        this.showProposalRepo = showProposalRepo;
        this.customerRepo = customerRepo;
        this.customerRepRepo = customerRepRepo;
    }

    /**
     * Analyzes a proposal by accessing it via a proposal code/link.
     * For now, we'll simulate accessing by proposal ID since the code mechanism
     * is not yet implemented in the current codebase.
     * 
     * @param proposalCode the proposal access code (simulated as proposal ID)
     * @return the show proposal for analysis
     * @throws IllegalArgumentException if proposal not found or not accessible
     */
    public ShowProposal analyzeProposal(String proposalCode) {
        // For now, we'll treat the proposalCode as a proposal ID
        // In a full implementation, this would lookup via ProposalAccessCode entity
        try {
            Long proposalId = Long.parseLong(proposalCode);
            Optional<ShowProposal> proposalOpt = showProposalRepo.ofIdentity(proposalId);
            
            if (proposalOpt.isEmpty()) {
                throw new IllegalArgumentException("Proposal not found with code: " + proposalCode);
            }
            
            ShowProposal proposal = proposalOpt.get();
            
            // Verify the proposal is in a state that allows customer access
            if (proposal.getStatus() == null) {
                throw new IllegalArgumentException("Proposal is not in a valid state for analysis");
            }
            
            // For enhanced security, we could verify the authenticated user
            // has access to this proposal based on their customer association
            validateCustomerAccess(proposal);
            
            return proposal;
            
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid proposal code format: " + proposalCode);
        }
    }

    /**
     * Validates that the current authenticated user has access to the proposal.
     * This is a simplified check - in a full implementation this would be more robust.
     */
    private void validateCustomerAccess(ShowProposal proposal) {
        // For now, we'll do a basic validation
        // In the future, this could check ProposalAccessCode associations
        SystemUser currentUser = authz.session().map(s -> s.authenticatedUser()).orElse(null);
        if (currentUser == null) {
            throw new IllegalArgumentException("Authentication required to access proposal");
        }
        
        // Additional validation could be added here to check if the user's customer
        // matches the proposal's originating show request customer
    }

    /**
     * Gets a downloadable link or generates content for the proposal.
     * This is a placeholder for the download functionality mentioned in US370.
     */
    public String generateProposalDownloadContent(ShowProposal proposal) {
        if (proposal == null) {
            throw new IllegalArgumentException("Proposal cannot be null");
        }
        
        // This is a simplified implementation
        // In a full system, this would generate a formatted document (PDF, etc.)
        StringBuilder content = new StringBuilder();
        content.append("Show Proposal Analysis\n");
        content.append("====================\n\n");
        content.append("Proposal ID: ").append(proposal.getId()).append("\n");
        content.append("Status: ").append(proposal.getStatus()).append("\n");
        content.append("Total Drones: ").append(proposal.getTotalNumberOfDrones()).append("\n");
        content.append("Created: ").append(proposal.getCreatedAt()).append("\n");
        
        if (proposal.getOriginatingShowRequest() != null) {
            content.append("Show Request ID: ").append(proposal.getOriginatingShowRequest().getId()).append("\n");
            content.append("Location: ").append(proposal.getOriginatingShowRequest().getLocation()).append("\n");
            content.append("Date: ").append(proposal.getOriginatingShowRequest().getDate()).append("\n");
            content.append("Duration: ").append(proposal.getOriginatingShowRequest().getDuration()).append(" minutes\n");
        }
        
        if (proposal.getSimulationVideoLink() != null) {
            content.append("Simulation Video: ").append(proposal.getSimulationVideoLink()).append("\n");
        }
        
        content.append("\nDrone Models:\n");
        proposal.getProposedDroneModels().forEach(cfg -> {
            content.append("- ").append(cfg.getDroneModel().getModelName())
                   .append(" (Qty: ").append(cfg.getQuantity()).append(")\n");
        });
        
        content.append("\nFigures:\n");
        proposal.getFigures().forEach(figure -> {
            content.append("- ").append(figure.getDescription()).append("\n");
        });
        
        return content.toString();
    }
}
