package com.shodrone.presentation.ShowProposal;

import com.shodrone.showProposalManagement.application.AddVideoToShowController;
import com.shodrone.showProposalManagement.application.ListShowProposalsController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class AddVideoToShowUI extends AbstractUI {

    private final ListShowProposalsController listController = new ListShowProposalsController();
    private final AddVideoToShowController addVideoController = new AddVideoToShowController();

    @Override
    protected boolean doShow() {
        System.out.println("== 🎬 Add Simulation Video to Show Proposal ==");

        Iterable<ShowProposal> proposals = listController.showDraftProposals();
        for (ShowProposal proposal : proposals) {
            System.out.printf("ID: %d | ShowRequest: %d | Status: %s%n",
                    proposal.getId(),
                    proposal.getOriginatingShowRequest().getId(),
                    proposal.getStatus());
        }

        Long proposalId = readValidatedLong("Show Proposal ID: ", "Invalid ID.");
        String videoLink = Console.readLine("Simulation Video Link: ");

        try {
            addVideoController.addVideoToShowProposal(proposalId, videoLink);
            System.out.println("✅ Video added successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Video to Show Proposal";
    }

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
}