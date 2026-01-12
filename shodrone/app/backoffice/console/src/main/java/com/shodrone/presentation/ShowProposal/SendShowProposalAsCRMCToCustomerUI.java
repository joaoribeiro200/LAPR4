package com.shodrone.presentation.ShowProposal;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.SendShowProposalAsCRMCToCustomerController;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SendShowProposalAsCRMCToCustomerUI extends AbstractUI {
    private ShowProposal selectedProposal;

    private final SendShowProposalAsCRMCToCustomerController controller =
            new SendShowProposalAsCRMCToCustomerController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().showProposals(),
                    PersistenceContext.repositories().showRequests(),
                    PersistenceContext.repositories().customers(),
                    PersistenceContext.repositories().proposalTemplates()

            );


    @Override
    protected boolean doShow() {
        final Iterable<ShowProposal> allProposals = controller.listShowProposalsByStatus();

        if (!allProposals.iterator().hasNext()) {
            System.out.println("There are no show proposals available.");
            return false;
        }

        System.out.println("Available Show Proposals:");
        for (ShowProposal proposal : allProposals) {
            ShowRequest request = proposal.getOriginatingShowRequest();
            String customerName = "Unknown";

            VATNumber vat = request.getVatCostumer();
            Optional<Customer> customerOpt = controller.findCustomerByVat(vat);
            if (customerOpt.isPresent()) {
                customerName = customerOpt.get().name();
            }

            System.out.printf("ID: %d | Status: %s | Customer: %s | Show Date: %s | Time: %s | Drones: %d%n",
                    proposal.identity(),
                    proposal.getStatus(),
                    customerName,
                    request.getDate(),
                    request.getTime(),
                    proposal.getTotalNumberOfDrones());
        }

        final Long selectedId = Console.readLong("Enter the ID of the proposal to send: ");

        Optional<ShowProposal> selectedOpt = controller.findProposalById(selectedId);
        if (selectedOpt.isEmpty()) {
            System.out.println("No proposal found with the given ID.");
            return false;
        }

        try {
            controller.sendProposalToCustomer(selectedOpt.get().getId());
            System.out.println("Proposal sent successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }

        return true;
    }

    @Override
    public String headline() {
        return "Send show proposal to the customer ";
    }
}
