package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.ListMaintenanceHistoryController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ListMaintenanceHistoryUI extends AbstractUI {

    private final ListMaintenanceHistoryController controller = new ListMaintenanceHistoryController(
                    AuthzRegistry.authorizationService(), PersistenceContext.repositories().drones());

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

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

        final String option = Console.readLine("Do you want to filter by date range? (Y/N): ").trim().toUpperCase();

        List<RecordMaintenance> records;

        try {
            if ("Y".equals(option)) {
                final String startInput = promptNonEmptyWithExit("Enter start date (dd/MM/yyyy) (or '0' to cancel): ");
                if (startInput == null) return cancel();

                final String endInput = promptNonEmptyWithExit("Enter end date (dd/MM/yyyy) (or '0' to cancel): ");
                if (endInput == null) return cancel();

                LocalDate startDate = LocalDate.parse(startInput, DATE_FORMAT);
                LocalDate endDate = LocalDate.parse(endInput, DATE_FORMAT);

                if (endDate.isBefore(startDate)) {
                    System.out.println("⚠️ End date must be after start date.");
                    return false;
                }
                records = controller.listMaintenanceRecordsBetweenDates(serialNumber, startDate, endDate);
            } else {
                records = controller.listAllMaintenanceRecords(serialNumber);
            }

            if (records.isEmpty()) {
                System.out.println("ℹ️ No maintenance records found for this drone.");
                return false;
            }
            printMaintenanceRecords(records);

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
    public String headline() {return "List Drone Maintenance History";}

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

    private void printMaintenanceRecords(List<RecordMaintenance> records) {
        System.out.println("🔧 Maintenance Records:");
        System.out.println("------------------------------------");
        for (RecordMaintenance record : records) {
            System.out.printf("Record ID: %d%n", record.identity());
            System.out.printf("Maintenance Type ID: %d%n", record.maintenanceTypeId());
            System.out.printf("Description: %s%n", record.description());
            System.out.printf("Recorded At: %s%n", record.recordedAt().format(DATE_TIME_FORMAT));
            System.out.printf("Current Usage Time: %d mins%n", record.actualSessionTimeMinutes());
            System.out.printf("Registered By: %s%n", record.user().username());
            System.out.println("------------------------------------");
        }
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