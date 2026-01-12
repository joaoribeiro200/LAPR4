package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.EditMaintenanceTypeController;
import com.shodrone.dronemanagement.application.ListMaintenanceTypeController;
import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class EditMaintenanceTypeUI extends AbstractUI {
    private final EditMaintenanceTypeController editController = new EditMaintenanceTypeController();
    private final ListMaintenanceTypeController listController = new ListMaintenanceTypeController();

    @Override
    protected boolean doShow() {
        // List all maintenance types using the existing UI
        System.out.println("Available Maintenance Types:");
        System.out.println("---------------------------");
        System.out.printf("%-5s%-20s%-40s%-10s%n", "ID", "Name", "Description", "Resets Usage Time");
        System.out.println("--------------------------------------------------------------------------------");

        Iterable<MaintenanceTypeDTO> types = listController.listMaintenanceTypes();
        boolean hasTypes = false;
        for (MaintenanceTypeDTO type : types) {
            hasTypes = true;
            System.out.printf("%-5d%-20s%-40s%-10s%n",
                    type.getId(),
                    type.getName(),
                    type.getDescription(),
                    type.getResetsUsageTime());
        }
        System.out.println("--------------------------------------------------------------------------------");

        if (!hasTypes) {
            System.out.println("No maintenance types found in the system.");
            return false;
        }

        // Get maintenance type ID to edit
        Long maintenanceTypeId = null;
        boolean validId = false;
        while (!validId) {
            try {
                maintenanceTypeId = Console.readLong("Enter the ID of the maintenance type to edit (0 to cancel): ");
                if (maintenanceTypeId == 0) {
                    return false;
                }
                // Verify if the ID exists
                boolean idExists = false;
                for (MaintenanceTypeDTO type : types) {
                    if (type.getId().equals(maintenanceTypeId)) {
                        idExists = true;
                        break;
                    }
                }
                if (!idExists) {
                    System.out.println("Error: Maintenance type with ID " + maintenanceTypeId + " does not exist.");
                    continue;
                }
                validId = true;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }

        // Check if it can be edited
        if (!editController.canEditMaintenanceType(maintenanceTypeId)) {
            System.out.println("This maintenance type cannot be edited because it has associated maintenance records.");
            return false;
        }

        // Show options
        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Edit maintenance type");
        System.out.println("2. Delete maintenance type");
        System.out.println("0. Cancel");
        
        int option = -1;
        while (option < 0 || option > 2) {
            try {
                option = Console.readInteger("Select an option: ");
                if (option < 0 || option > 2) {
                    System.out.println("Please select a valid option (0-2).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        if (option == 0) {
            return false;
        }

        if (option == 2) {
            // Delete maintenance type
            try {
                editController.deleteMaintenanceType(maintenanceTypeId);
                System.out.println("Maintenance type deleted successfully.");
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            return false;
        }

        // Edit maintenance type
        String newName = Console.readLine("New name (press Enter to keep current): ");
        String newDescription = Console.readLine("New description (press Enter to keep current): ");
        Boolean newResetsUsageTime = null;
        String resetsUsageTimeStr = Console.readLine("Reset usage time? (y/n, press Enter to keep current): ");
        if (!resetsUsageTimeStr.isEmpty()) {
            newResetsUsageTime = resetsUsageTimeStr.equalsIgnoreCase("y");
        }

        try {
            MaintenanceTypeDTO updatedType = editController.editMaintenanceType(
                maintenanceTypeId,
                newName.isEmpty() ? null : newName,
                newDescription.isEmpty() ? null : newDescription,
                newResetsUsageTime
            );
            System.out.println("\nMaintenance type updated successfully:");
            System.out.println("--------------------------------------");
            System.out.printf("%-5s%-20s%-40s%-10s%n", "ID", "Name", "Description", "Resets Usage Time");
            System.out.println("--------------------------------------------------------------------------------");
            System.out.printf("%-5d%-20s%-40s%-10s%n",
                updatedType.getId(),
                updatedType.getName(),
                updatedType.getDescription(),
                updatedType.getResetsUsageTime());
            System.out.println("--------------------------------------------------------------------------------");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }

        return false;
    }

    @Override
    public String headline() {
        return "Edit Maintenance Type";
    }
}