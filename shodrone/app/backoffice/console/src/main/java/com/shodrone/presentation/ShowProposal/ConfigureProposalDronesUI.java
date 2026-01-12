package com.shodrone.presentation.ShowProposal;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.showProposalManagement.application.ConfigureProposalDronesController;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import java.util.Optional;

public class ConfigureProposalDronesUI extends AbstractUI {

    private final ConfigureProposalDronesController controller = new ConfigureProposalDronesController();

    @Override
    protected boolean doShow() {
        System.out.println("== 📋 Editable Show Proposals (DRAFT) ==");

        List<ShowProposal> proposals = controller.getModifiableShowProposals();
        if (proposals.isEmpty()) {
            System.out.println("⚠ No editable (DRAFT) proposals available.");
            return false;
        }

        for (ShowProposal proposal : proposals) {
            System.out.printf("ID: %d | ShowRequest: %s | # Max Drones: %d | Status: %s%n",
                    proposal.getId(),
                    proposal.getOriginatingShowRequest().getProposal(),
                    proposal.getTotalNumberOfDrones(),
                    proposal.getStatus());
            System.out.println("  Configured Drone Models:");
            for (ProposedDroneConfiguration cfg : proposal.getProposedDroneModels()) {
                DroneModel model = cfg.getDroneModel();
                String modelName = (model != null && model.toDTO() != null) ? model.toDTO().getModelName() : "N/A";
                System.out.printf("    - ID: %d | %s (Qty: %d)%n", model.identity(), modelName, cfg.getQuantity());
            }
            System.out.println("--------------------------------------------------");
        }

        Long proposalId = (long) Console.readInteger("Enter the ID of the proposal: ");
        Optional<ShowProposal> selectedProposalOpt = proposals.stream()
                .filter(p -> p.getId().equals(proposalId))
                .findFirst();

        if (selectedProposalOpt.isEmpty()) {
            System.out.println("❌ Invalid proposal ID.");
            return false;
        }
        ShowProposal selectedProposal = selectedProposalOpt.get();

        List<DroneModel> availableModels = controller.getAvailableDroneModels();
        if (availableModels.isEmpty()) {
            System.out.println("⚠ No drone models available in inventory.");
            return false;
        }

        System.out.println("Available Drone Models:");
        for (DroneModel model : availableModels) {
            System.out.printf("ID: %d | %s%n", model.identity(), model.toDTO().getModelName());
        }

        Long modelId = (long) Console.readInteger("Enter the ID of the drone model: ");
        Optional<DroneModel> selectedModelOpt = availableModels.stream()
                .filter(m -> m.identity().equals(modelId))
                .findFirst();

        if (selectedModelOpt.isEmpty()) {
            System.out.println("❌ Invalid drone model ID.");
            return false;
        }
        DroneModel selectedModel = selectedModelOpt.get();

        int maxAvailable = controller.getAvailableQuantityForModel(selectedModel.identity());
        System.out.printf("Maximum available quantity for this model: %d%n", maxAvailable);

        int quantity = Console.readInteger("Enter desired quantity (0 to remove): ");
        if (quantity < 0 || quantity > maxAvailable) {
            System.out.println("❌ Invalid quantity.");
            return false;
        }

        try {
            controller.configureDroneModel(selectedProposal.identity(), selectedModel.identity(), quantity);
            if (quantity > 0) {
                System.out.println("✅ Drone model added/updated successfully.");
            } else {
                System.out.println("✅ Drone model removed from proposal.");
            }
        } catch (Exception e) {
            System.out.println("❌ Failed to configure drone model: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "➕ Configure Drone Models in Proposal";
    }
}