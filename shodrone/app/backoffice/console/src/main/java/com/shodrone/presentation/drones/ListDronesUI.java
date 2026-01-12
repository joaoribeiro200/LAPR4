package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.ListDronesController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.dto.DroneDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;

public class ListDronesUI extends AbstractUI {

    private final ListDronesController controller = new ListDronesController();

    @Override
    protected boolean doShow() {
        System.out.println("Search drones by:");
        System.out.println("  1 - Status");
        System.out.println("  2 - Model name");
        System.out.println("  3 - List all drones");
        final String choice = Console.readLine("Choose option [1-3]").trim();

        List<DroneDTO> drones;
        switch (choice) {
            case "1":
                // --- Search by status ---
                final String raw = Console.readLine(
                        "Enter drone status (ACTIVATED, DEACTIVATED, MAINTENANCE)"
                );
                DroneStatus status;
                try {
                    status = DroneStatus.valueOf(raw.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid status: " + raw);
                    return false;
                }
                drones = controller.findDronesByStatus(status);
                break;

            case "2":
                // --- Search by model name ---
                final String modelName = Console.readLine("Enter model name");
                drones = controller.findDronesByModelName(modelName);
                break;

            case "3":
                // --- List all drones ---
                drones = controller.allDrones();
                break;

            default:
                System.out.println("Invalid option: " + choice);
                return false;
        }

        // --- Display results ---
        if (drones.isEmpty()) {
            System.out.println("No drones found.");
        } else {
            System.out.println("Found drones:");
            drones.forEach(dto -> System.out.printf(
                    " Serial=%s | Model=%s | Status=%s%n",
                    dto.getSerialNumber(),
                    dto.getModelName(), dto.getStatus()
            ));
        }
        return false;
    }

    @Override
    public String headline() {
        return "List All Drones";
    }
}