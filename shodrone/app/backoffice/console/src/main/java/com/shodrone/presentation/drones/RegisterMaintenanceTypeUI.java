package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.RegisterMaintenanceTypeController;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class RegisterMaintenanceTypeUI extends AbstractUI {

    private final RegisterMaintenanceTypeController theController = new RegisterMaintenanceTypeController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories().maintenanceTypes());

    @Override
    protected boolean doShow() {
        final String name = Console.readNonEmptyLine("Maintenance Type Name: ", "Please provide a name for the maintenance type.");
        final String description = Console.readLine("Maintenance Type Description: ");
        final boolean resetsUsageTime = Console.readBoolean("Does this maintenance type reset usage time? (y/n): ");

        try {
            this.theController.registerMaintenanceType(name, description, resetsUsageTime);
        } catch (final IntegrityViolationException e) {
            System.out.println("That name is already in use.");
            return false;
        } catch (final IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }

        System.out.println("Maintenance Type registered successfully.");
        return false;
    }

    @Override
    public String headline() {
        return "Register Maintenance Type";
    }
}
