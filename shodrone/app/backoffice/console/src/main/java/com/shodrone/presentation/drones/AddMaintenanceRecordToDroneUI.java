package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.AddMaintenanceRecordController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.dto.RecordMaintenanceDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.format.DateTimeFormatter;

public class AddMaintenanceRecordToDroneUI extends AbstractUI {

    private final AddMaintenanceRecordController controller = new AddMaintenanceRecordController(
                    PersistenceContext.repositories().drones(), PersistenceContext.repositories().maintenanceTypes(), AuthzRegistry.authorizationService());

    @Override
    protected boolean doShow() {
        final Iterable<Drone> allDrones = controller.listAllDrones();
        if (isEmpty(allDrones)) {
            System.out.println("⚠️ No drones found in the system.");
            return false;
        }
        printDroneList(allDrones);

        final String serialNumber = promptNonEmptyWithExit("Enter Serial Number of the drone (or '0' to cancel): ");
        if (serialNumber == null) return cancel();

        final Iterable<MaintenanceType> allMaintenanceTypes = controller.listAllMaintenanceTypes();
        if (!allMaintenanceTypes.iterator().hasNext()) {
            System.out.println("⚠️ No maintenance types found in the system.");
            return false;
        }
        printMaintenanceTypes(allMaintenanceTypes);

        final String maintenanceTypeInput = promptNonEmptyWithExit("Enter Maintenance Type ID: ");
        if (maintenanceTypeInput == null) return cancel();

        final String description = promptNonEmptyWithExit("Enter a brief description for this usage log: ");
        if (description == null) return cancel();

        try {
            System.out.println("\nAttempting to add maintenance record...");
            RecordMaintenanceDTO result = controller.addRecordToDrone(serialNumber, maintenanceTypeInput, description);
            printResult(result, serialNumber);

        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {return "Add Drone Maintenance Record";}

    private boolean isEmpty(Iterable<?> iterable) {return !iterable.iterator().hasNext();}

    private void printDroneList(Iterable<Drone> drones) {
        System.out.println("\n--- List of Drones ---");
        for (Drone drone : drones) {
            System.out.printf("Id: %s | Serial Number: %s | Model: %s | Status: %s | Current Usage: %d mins%n",
                    drone.identity(), drone.serialNumber(), drone.model().toDTO().getModelName(),
                    drone.status().name(), drone.currentUsageTime());
        }
        System.out.println("--------------------------------------\n");
    }

    private void printMaintenanceTypes(Iterable<MaintenanceType> types) {
        System.out.println("\n--- List of Maintenance Types ---");
        for (MaintenanceType type : types) {
            System.out.printf("Id: %s | Name: %s | Resets Usage Time: %s%n",
                    type.identity(), type.getName(), type.getResetsUsageTime());
        }
        System.out.println("--------------------------------------\n");
    }

    private void printResult(RecordMaintenanceDTO result, String serialNumber) {
        System.out.println("\n✅ Maintenance record added successfully!");
        System.out.println("------------------------------------");
        System.out.printf("Drone ID: %d (Serial: %s)%n", result.droneId, serialNumber);
        System.out.printf("Maintenance Type ID: %d%n", result.maintenanceTypeId);
        System.out.printf("Current Usage: %d mins%n", result.actualSessionTimeMinutes);
        System.out.println("Recorded At: " + result.recordedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        System.out.println("Description: " + result.description);
        System.out.println("Registered By: " + result.username);
        System.out.println("------------------------------------");
    }

    private String promptNonEmptyWithExit(String message) {
        while (true) {
            final String input = Console.readLine(message).trim();
            if (input.equals("0")) {
                return null;
            }
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("⚠️ Input cannot be empty. Please try again or type '0' to cancel.");
        }
    }

    private boolean cancel() {
        System.out.println("❎ Operation cancelled.");
        return false;
    }
}