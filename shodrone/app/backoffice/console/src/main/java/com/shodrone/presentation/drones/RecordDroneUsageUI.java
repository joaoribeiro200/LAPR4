package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.RecordDroneUsageController;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.UsageLog;
import com.shodrone.dronemanagement.dto.UsageLogDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.time.format.DateTimeFormatter;

public class RecordDroneUsageUI extends AbstractUI {

    private final RecordDroneUsageController controller = new RecordDroneUsageController(
            PersistenceContext.repositories().drones(),
            AuthzRegistry.authorizationService()
    );

    @Override
    protected boolean doShow() {
        System.out.println("1. Register Usage");
        System.out.println("2. List Usage Logs");
        System.out.println("0. Cancel");

        switch (Console.readOption(1, 2, 0)) {
            case 1 -> registerUsage();
            case 2 -> listUsageLogs();
            default -> System.out.println("Returning...");
        }
        return false;
    }

    private void registerUsage() {
        System.out.println("\n== Register Drone Usage ==");

        if (displayActiveDronesAndCheckIfEmpty()) return;

        final String serialNumber = promptNonEmptyWithExit("Enter Serial Number of the drone (or '0' to cancel): ");
        if (serialNumber == null) {cancel();return;}

        final int minutesUsed = Console.readInteger("Enter usage time in minutes: ");
        if (minutesUsed <= 0) {
            System.out.println("⚠️ Usage time must be a positive number of minutes.");
            return;
        }

        final String description = promptNonEmptyWithExit("Enter a brief description for this usage log (or '0' to cancel): ");
        if (description == null) {cancel();return;}

        try {
            UsageLogDTO result = controller.recordDroneUsage(serialNumber, minutesUsed, description);
            printUsageResult(result, serialNumber);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error " + e.getMessage());
        }
    }

    private void listUsageLogs() {
        System.out.println("\n== List Drone Usage Logs ==");

        if (displayActiveDronesAndCheckIfEmpty()) return;

        final String serialNumber = promptNonEmptyWithExit("Enter Serial Number of the drone (or '0' to cancel): ");
        if (serialNumber == null) {cancel();return;}

        try {
            final Iterable<UsageLog> logs = controller.getUsageLogsForDrone(serialNumber);

            if (!logs.iterator().hasNext()) {
                System.out.println("ℹ️ No usage logs found for drone " + serialNumber);
                return;
            }

            System.out.println("📄 Usage Logs for drone " + serialNumber + ":");
            for (UsageLog log : logs) {
                System.out.printf("• [%s] - %d mins - %s%n",
                        log.recordedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                        log.sessionUsageTimeMinutes(),
                        log.description());
            }
            System.out.println("------------------------------------");

        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private boolean displayActiveDronesAndCheckIfEmpty() {
        final Iterable<Drone> allDrones = controller.listAllActiveDrones();
        if (!allDrones.iterator().hasNext()) {
            System.out.println("⚠️ No drones found in the system.");
            return true;
        }

        for (Drone drone : allDrones) {
            System.out.printf("Id: %s | Serial Number: %s | Model: %s | Status: %s | Current Usage: %d mins%n",
                    drone.identity(), drone.serialNumber().toString(), drone.model().toDTO().getModelName(), drone.status().name(), drone.currentUsageTime());
        }
        return false;
    }

    private void printUsageResult(UsageLogDTO result, String serialNumber) {
        System.out.println("\n✅ Drone usage recorded successfully!");
        System.out.println("------------------------------------");
        System.out.printf("For Drone (ID): %d (Serial: %s)%n", result.droneId, serialNumber);
        System.out.println("Minutes Used: " + result.minutesUsed);
        System.out.println("Recorded At: " + result.recordedAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        System.out.println("Description: " + result.description);

        controller.findBySerialNumber(serialNumber).ifPresent(updatedDrone ->
                System.out.printf("Drone New Current Usage: %d mins%n", updatedDrone.currentUsageTime()));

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

    private void cancel() {
        System.out.println("❎ Operation cancelled.");
    }

    @Override
    public String headline() {return "Drone Usage Options";}
}