package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.ListDronesNeedingPreventiveMaintenanceController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ListDronesNeedingPreventiveMaintenanceUI extends AbstractUI {

    private final ListDronesNeedingPreventiveMaintenanceController controller =
            new ListDronesNeedingPreventiveMaintenanceController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories().drones(), PersistenceContext.repositories().maintenanceTypes());

    @Override
    protected boolean doShow() {
        final String option = Console.readLine("Do you want today's date? (Y/N): ").trim().toUpperCase();

        LocalDate date;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<Drone> dronesNeedingMaintenance;
        try {
            if ("N".equals(option)) {
                final String inputDate = promptNonEmptyWithExit("Enter reference date (dd/MM/yyyy) (or '0' to cancel): ");
                if (inputDate == null) return cancel();
                date = LocalDate.parse(inputDate, formatter);
            } else {
                date = LocalDate.now();
            }
            dronesNeedingMaintenance = controller.listDronesNeedingPreventiveMaintenance(date);

            if (dronesNeedingMaintenance.isEmpty()) {
                System.out.println("✅ No drones require preventive maintenance as of " + date.format(formatter));
            } else {
                System.out.println("\n⚠️ Drones requiring preventive maintenance:");
                System.out.println("---------------------------------------------------");
                for (Drone drone : dronesNeedingMaintenance) {
                    System.out.printf("Id: %s | Serial Number: %s | Model: %s | Status: %s%n",
                        drone.identity(), drone.serialNumber().toString(), drone.model().toDTO().getModelName(), drone.status().name());
                }
                System.out.println("---------------------------------------------------");
            }
        } catch (DateTimeParseException e) {
            System.out.println("❌ Invalid date format. Please use dd/MM/yyyy.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {return "List Drones Needing Preventive Maintenance";}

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