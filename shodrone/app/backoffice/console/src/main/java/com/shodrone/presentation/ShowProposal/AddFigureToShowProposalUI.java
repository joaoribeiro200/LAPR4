package com.shodrone.presentation.ShowProposal;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.application.AddFigureToShowProposalController;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.*;
import java.util.function.Function;

public class AddFigureToShowProposalUI extends AbstractUI {

    private final AddFigureToShowProposalController controller = new AddFigureToShowProposalController();

    @Override
    protected boolean doShow() {
        System.out.println("== 📋 List of Modifiable Show Proposals ==");

        Iterable<ShowProposal> proposals = controller.getModifiableShowProposals();
        if (!proposals.iterator().hasNext()) {
            System.out.println("⚠ No modifiable (DRAFT) proposals available.");
            return false;
        }

        for (ShowProposal proposal : proposals) {
            System.out.printf("ID: %d | ShowRequest: %d | # Drones: %d | Status: %s%n",
                    proposal.getId(),
                    proposal.getOriginatingShowRequest().getId(),
                    proposal.getTotalNumberOfDrones(),
                    proposal.getStatus());

            System.out.println("  Drone Models:");
            for (ProposedDroneConfiguration cfg : proposal.getProposedDroneModels()) {
                DroneModel model = cfg.getDroneModel();
                System.out.printf("    - %s%n", model.toDTO().getModelName());
            }

            System.out.println("  Figures:");
            for (Figure fig : proposal.getFigures()) {
                System.out.printf("    - %s%n", fig.getDescription());
            }

            System.out.printf("  Estimated duration: %d%n", proposal.getOriginatingShowRequest().getDuration());
            System.out.printf("  Template: %s%n", proposal.getTemplate() != null ? proposal.getTemplate().getTemplateName() : "N/A");
            System.out.printf("  Simulation Video: %s%n", proposal.getSimulationVideoLink() != null ? proposal.getSimulationVideoLink() : "N/A");
            System.out.println("--------------------------------------------------");
        }

        ShowProposal selectedProposal = selectFromIterable(
                proposals,
                "Select a proposal to add a figure to:",
                proposal -> String.format("Proposal ID: %d (ShowRequest %d)", proposal.getId(), proposal.getOriginatingShowRequest().getId())
        );

        if (selectedProposal == null) {
            System.out.println("❌ No proposal selected.");
            return false;
        }

        Iterable<DroneModel> droneModels = controller.getDroneModelsFromProposal(selectedProposal);
        if (!droneModels.iterator().hasNext()) {
            System.out.println("⚠ This proposal has no drone models configured.");
            return false;
        }

        Iterable<Figure> figures = controller.getActiveFigures();
        if (!figures.iterator().hasNext()) {
            System.out.println("⚠ No active figures available.");
            return false;
        }

        Figure selectedFigure = selectFromIterable(
                figures,
                "Select a figure to add:",
                fig -> String.format("ID: %d | %s", fig.identity(), fig.getDescription())
        );

        if (selectedFigure == null) {
            System.out.println("❌ No figure selected.");
            return false;
        }

        Map<Long, Long> droneTypeToModelMap = new HashMap<>();

        for (DroneType droneType : selectedFigure.getRequiredDroneTypes()) {
            System.out.printf("Assign a drone model to required drone type: %s%n", droneType.getName());

            DroneModel selectedModel = selectFromIterable(
                    droneModels,
                    "Select drone model:",
                    model -> String.format("ID: %d - %s", model.identity(), model.toDTO().getModelName())
            );

            if (selectedModel == null) {
                System.out.println("❌ Drone model selection cancelled.");
                return false;
            }

            droneTypeToModelMap.put(droneType.identity(), selectedModel.identity());
        }

        try {
            controller.addFigureToProposal(selectedProposal.identity(), selectedFigure.identity(), droneTypeToModelMap);
            System.out.println("✅ Figure added successfully.");
        } catch (Exception e) {
            System.out.println("❌ Failed to add figure: " + e.getMessage());
        }

        return false;
    }

    /**
     * Método auxiliar para selecionar um item de um Iterable
     */
    private <T> T selectFromIterable(Iterable<T> items, String prompt, Function<T, String> displayFunction) {
        System.out.println(prompt);

        List<T> itemList = new ArrayList<>();
        for (T item : items) {
            itemList.add(item);
        }

        if (itemList.isEmpty()) {
            return null;
        }

        for (int i = 0; i < itemList.size(); i++) {
            System.out.printf("%d - %s%n", i + 1, displayFunction.apply(itemList.get(i)));
        }

        System.out.println("0 - Cancelar");

        int option;
        do {
            option = Console.readInteger("Escolha uma opção:");
            if (option == 0) {
                return null;
            }
        } while (option < 0 || option > itemList.size());

        return option == 0 ? null : itemList.get(option - 1);
    }

    @Override
    public String headline() {
        return "➕ Add Figure to Show Proposal";
    }
}