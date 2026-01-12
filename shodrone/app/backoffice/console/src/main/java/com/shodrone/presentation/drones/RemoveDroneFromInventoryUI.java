package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.RemoveDroneFromInventoryController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.SerialNumber;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class RemoveDroneFromInventoryUI extends AbstractUI {

    private final RemoveDroneFromInventoryController controller = new RemoveDroneFromInventoryController(
            AuthzRegistry.authorizationService(),
            PersistenceContext.repositories().drones()
    );

    @Override
    protected boolean doShow() {
        List<Drone> list = new ArrayList<>();
        controller.listAllDrones().forEach(list::add);

        if (list.isEmpty()) {
            System.out.println(">> No drones in inventory.");
            return false;
        }

        System.out.println("\n=== Remove a Drone ===");
        for (int i = 0; i < list.size(); i++) {
            Drone d = list.get(i);
            System.out.printf("%d. %s (model %s)%n",
                    i + 1,
                    d.serialNumber(),
                    d.toDTO().getModelName());
        }

        int choice;
        while (true) {
            choice = Console.readInteger("Select drone to remove (0 to cancel): ");
            if (choice == 0) {
                System.out.println(">> Cancelled.");
                return false;
            }
            if (choice < 1 || choice > list.size()) {
                System.out.printf("Invalid option. Please enter a number between 1 and %d, or 0 to cancel.%n", list.size());
            } else {
                break;
            }
        }


        Drone selected = list.get(choice - 1);
        SerialNumber sn = selected.serialNumber();
        controller.removeDrone(sn);

        System.out.println(">> Removed drone " + sn);
        return false;
    }

    @Override
    public String headline() {
        return "Remove Drone from Inventory";
    }
}