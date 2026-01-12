package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.RegisterDroneModelController;
import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

import java.util.*;
import java.util.stream.Collectors;

public class RegisterDroneModelUI extends AbstractUI {

    private final RegisterDroneModelController controller = new RegisterDroneModelController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories().droneModels()
    );

    @Override
    protected boolean doShow() {
        final String name = Console.readLine("Name");
        final String maker = Console.readLine("Manufacturer (optional, leave empty if not known)");
        final String langsInput = Console.readLine("Languages (separated by comma)");
        final Set<String> langs = Arrays.stream(langsInput.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        final Map<Double, Double> windMap = new LinkedHashMap<>();
        String mais;
        do {
            final Double max = Console.readDouble("Max wind speed (m/s)");
            final Double tol = Console.readDouble("Tolerance (meters)");
            windMap.put(max, tol);
            mais = Console.readLine("Add another wind tolerance step? (y/n)");
        } while ("y".equalsIgnoreCase(mais));

        final int maintenanceThresholdMinutes = Console.readInteger("Maintenance Threshold Minutes: ");

        try {
            final DroneModelDTO dto = new DroneModelDTO(name, maker, langs, windMap, maintenanceThresholdMinutes);
            final DroneModelDTO saved = controller.registerDroneModel(dto);
            System.out.println("Registered model with success: " + saved.getModelName());
        } catch (IllegalArgumentException e) {
            // catches empty-name or empty-languages errors (and any other arg checks)
            System.out.println("Validation error: " + e.getMessage());
        } catch (IntegrityViolationException e) {
            // catches “already exists”
            System.out.println("This model already exists. Try another one.");
        }

        // return to menu in all cases
        return false;
    }


    @Override
    public String headline() {
        return "Register Drone Model";
    }
}