package com.shodrone.presentation.ShowProposal;

import com.shodrone.ShowRequestMangement.application.ListShowRequestController;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.showProposalManagement.application.CreateShowProposalController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class CreateShowProposalUI extends AbstractUI {

    private final CreateShowProposalController controller = new CreateShowProposalController();
    private final ListShowRequestController listShowRequestsController = new ListShowRequestController();

    @Override
    protected boolean doShow() {
        System.out.println("== 🎆 Create New Show Proposal ==");

        // 1. List available Show Requests
        Iterable<ShowRequest> allShowRequests = listShowRequestsController.showRequestsWithoutProposal();
        System.out.println("Available Show Requests:");
        for (ShowRequest sr : allShowRequests) {
            System.out.printf("ID: %d | Customer: %s | Date: %s%n", sr.getId(), sr.getVatCostumer(), sr.getDate());
        }

        // 2. Ask user for the ID
        final Long showRequestId = readValidatedLong("Show Request ID: ", "Invalid ID.");
        final int totalDrones = readValidatedInt("Total number of drones: ", "Must be a positive integer.", i -> i > 0);

        ShowProposalDTO dto = new ShowProposalDTO();
        dto.setOriginatingShowRequestId(showRequestId);
        dto.setTotalNumberOfDrones(totalDrones);

        try {
            ShowProposal proposal = controller.createShowProposal(dto);
            System.out.printf("✅ Show Proposal created successfully! ID: %s%n", proposal.identity());
        } catch (IllegalArgumentException ex) {
            System.out.println("❌ Error: " + ex.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Show Proposal";
    }

    // ===============================
    // Input validations methods
    // ===============================

    private Long readValidatedLong(String prompt, String errorMsg) {
        while (true) {
            String input = Console.readLine(prompt);
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("⚠️  " + errorMsg);
            }
        }
    }

    private int readValidatedInt(String prompt, String errorMsg, java.util.function.IntPredicate validator) {
        while (true) {
            String input = Console.readLine(prompt);
            try {
                int value = Integer.parseInt(input);
                if (validator.test(value)) {
                    return value;
                }
            } catch (NumberFormatException ignored) {}
            System.out.println("⚠️  " + errorMsg);
        }
    }
}