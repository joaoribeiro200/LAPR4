package com.shodrone.presentation.ShowProposal;

import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.AcceptProposalAsCRMController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class AcceptProposalAsCRMUI extends AbstractUI {

    private final AcceptProposalAsCRMController controller =
            new AcceptProposalAsCRMController(
                    PersistenceContext.repositories().showProposals(),
                    AuthzRegistry.authorizationService()
            );

    @Override
    protected boolean doShow() {
        System.out.println("1. Finalize Customer-Accepted Proposals");
        System.out.println("2. Respond to Customer-Rejected Proposals and Resend");
        System.out.println("0. Exit");

        final int option = Console.readOption(1, 2, 0);

        try {
            switch (option) {
                case 1:
                    return handleFinalizeAcceptedProposals();
                case 2:
                    return handleRespondToRejectedProposals();
                case 0:
                    return false;
                default:
                    System.out.println("❌ Invalid option. Please try again.");
                    return true;
            }
        } catch (Exception e) {
            System.out.println("❌ An unexpected error occurred: " + e.getMessage());
            return false;
        }
    }

    private boolean handleFinalizeAcceptedProposals() {
        System.out.println("\n--- Finalizing Customer-Accepted Proposals ---");
        final List<ShowProposal> proposals = controller.listCustomerAcceptedProposals();
        if (proposals.isEmpty()) {
            System.out.println("⚠️ No proposals currently accepted by customers found.");
            return true;
        }

        final ShowProposal selectedProposal = selectProposal(proposals, "Select a proposal to finalize as SCHEDULED");
        if (selectedProposal == null) {
            return cancel("Finalization");
        }

        try {
            controller.acceptProposal(selectedProposal);
            System.out.println("✅ Proposal ID: " + selectedProposal.identity() + " finalized as SCHEDULED.");
        } catch (IllegalStateException e) {
            System.out.println("❌ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ An unexpected error occurred while finalizing proposal: " + e.getMessage());
        }
        return true;
    }

    private boolean handleRespondToRejectedProposals() {
        System.out.println("\n--- Responding to Customer-Rejected Proposals ---");
        final List<ShowProposal> proposals = controller.listCustomerRejectedProposals();
        if (proposals.isEmpty()) {
            System.out.println("⚠️ No proposals currently rejected by customers found.");
            return true;
        }

        final ShowProposal selectedProposal = selectProposal(proposals, "Select a rejected proposal to respond to");
        if (selectedProposal == null) {
            return cancel("Response and Resend");
        }

        System.out.println("\n--- Selected Proposal Details ---");
        System.out.println("Proposal ID: " + selectedProposal.identity());
        System.out.println("Request ID: " + selectedProposal.getOriginatingShowRequest().identity());
        System.out.println("Customer Feedback: " + (selectedProposal.getFeedback() != null ? selectedProposal.getFeedback() : "N/A"));
        System.out.println("-------------------------------\n");

        final String crmResponse = Console.readLine("Enter your response to the customer (this will be recorded and the proposal resent): ");
        if (crmResponse.trim().isEmpty()) {
            System.out.println("⚠️ CRM response cannot be empty. Operation cancelled.");
            return true;
        }

        try {
            controller.respondAndResendProposal(selectedProposal, crmResponse);
            System.out.println("✅ Proposal ID: " + selectedProposal.identity() + " has been updated with your response and resent to the customer.");
            System.out.println("   New Status: " + selectedProposal.getStatus());
        } catch (IllegalStateException e) {
            System.out.println("❌ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ An unexpected error occurred while responding to proposal: " + e.getMessage());
        }
        return true;
    }

    private ShowProposal selectProposal(List<ShowProposal> proposals, String promptMessage) {
        if (proposals.isEmpty()) {
            return null;
        }

        System.out.println("\n--- Available Proposals ---");
        int index = 1;
        for (ShowProposal proposal : proposals) {
            String feedback = proposal.getFeedback() != null ? proposal.getFeedback() : "N/A";
            String emailRef = proposal.getCustomerAcceptanceEmailReference() != null
                    ? proposal.getCustomerAcceptanceEmailReference()
                    : "N/A";
            System.out.printf("%d. ID: %d | Proposal: %s | Feedback: %s | Customer Representative: %s%n",
                    index++, proposal.identity(),
                    proposal.getOriginatingShowRequest().getProposal(),
                    feedback, emailRef);
        }

        System.out.println("0. Cancel");
        final int option = Console.readInteger(promptMessage + " (choose number): ");
        if (option == 0) {
            return null;
        }

        if (option < 1 || option > proposals.size()) {
            System.out.println("❌ Invalid option selected.");
            return null;
        }

        return proposals.get(option - 1);
    }

    private boolean cancel(String operationName) {
        System.out.println("❎ " + operationName + " operation cancelled.");
        return true;
    }

    @Override
    public String headline() {
        return "CRM Proposal Management";
    }
}