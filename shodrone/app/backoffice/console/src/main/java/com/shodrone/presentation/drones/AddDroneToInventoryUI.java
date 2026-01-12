package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.AddDroneToInvetoryController;
import com.shodrone.dronemanagement.dto.DroneDTO;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

public class AddDroneToInventoryUI extends AbstractUI {

    private final AddDroneToInvetoryController controller = new AddDroneToInvetoryController(
            AuthzRegistry.authorizationService(),
            PersistenceContext.repositories().droneModels(),
            PersistenceContext.repositories().drones()
    );

    @Override
    protected boolean doShow() {
        final String serialNumber = Console.readLine("Serial number");
        final String modelName    = Console.readLine("Model name");

        final DroneDTO dto = new DroneDTO(serialNumber, modelName, "activated", 0);
        try {
            final DroneDTO saved = controller.addDroneToInventory(dto);
            System.out.printf(
                    "Drone successfully added to inventory:%n" +
                            "  • Serial Number: %s%n" +
                            "  • Model Name:    %s%n" +
                            "  • Status:        %s%n",
                    saved.getSerialNumber(),
                    saved.getModelName(),
                    saved.getStatus()
            );

        } catch (IllegalArgumentException e) {
            // Thrown if the modelName isn’t found
            System.out.println("Error: " + e.getMessage());
        } catch (IntegrityViolationException e) {
            // Thrown if serialNumber already exists
            System.out.println("This drone already exists in the inventory. Try another one.");
        }
        return false;
    }

    @Override
    public String headline() {
        return "Add Drone to Inventory";
    }
}