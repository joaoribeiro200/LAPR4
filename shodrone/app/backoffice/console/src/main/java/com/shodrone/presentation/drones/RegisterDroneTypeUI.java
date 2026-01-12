package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.RegisterDroneTypeController;
import com.shodrone.dronemanagement.domain.DroneType;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

public class RegisterDroneTypeUI extends AbstractUI {

    private final RegisterDroneTypeController theController = new RegisterDroneTypeController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Registration of a new drone type ===");

        final String name = Console.readLine("Drone type's name:");
        final String description = Console.readLine("Description:");

        try {
            final DroneType droneType = theController.registerDroneType(name, description);
            System.out.printf("Type of drone '%s' registered succesfully!!%n", droneType.getName());
            return true;
        } catch (final Exception e) {
            System.out.println("Error registering drone type: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String headline() {
        return "Register a drone type";
    }
}