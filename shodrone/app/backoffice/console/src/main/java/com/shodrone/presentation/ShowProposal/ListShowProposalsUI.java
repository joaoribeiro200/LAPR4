package com.shodrone.presentation.ShowProposal;

import com.shodrone.showProposalManagement.application.ListShowProposalsController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.figuremanagement.domain.Figure;
import eapli.framework.presentation.console.AbstractUI;

public class ListShowProposalsUI extends AbstractUI {

    private final ListShowProposalsController controller = new ListShowProposalsController();

    @Override
    protected boolean doShow() {
        System.out.println("== 📋 List of Show Proposals ==");

        Iterable<ShowProposal> proposals = controller.allShowProposals();
        for (ShowProposal proposal : proposals) {
            System.out.printf("ID: %d | ShowRequest: %d | # Drones: %d | Status: %s%n",
                    proposal.getId(),
                    proposal.getOriginatingShowRequest().getId(),
                    proposal.getTotalNumberOfDrones(),
                    proposal.getStatus());

            System.out.println("  Drone Models:");
            proposal.getProposedDroneModels().forEach(cfg -> {
                DroneModel model = cfg.getDroneModel();
                System.out.printf("    - %s (Qty: %d)%n", model.getModelName(), cfg.getQuantity());
            });

            System.out.println("  Figures:");
            for (Figure fig : proposal.getFigures()) {
                System.out.printf("    - %s%n", fig.getFigureId());
            }

            System.out.printf("  Estimated duration: %s%n", proposal.getOriginatingShowRequest().getDuration());
            System.out.printf("  Template: %s%n", proposal.getTemplate() != null ? proposal.getTemplate().getTemplateName() : "N/A");
            System.out.printf("  Simulation Video: %s%n", proposal.getSimulationVideoLink() != null ? proposal.getSimulationVideoLink() : "N/A");
            System.out.println("--------------------------------------------------");
        }
        return false;
    }

    @Override
    public String headline() {
        return "List Show Proposals";
    }
}