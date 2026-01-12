package com.shodrone.bootstrapers.demo;

import com.shodrone.dronemanagement.application.RegisterDroneModelController;
import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

import java.util.*;

public class DroneModelBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(DroneModelBootstrapper.class);

    private final RegisterDroneModelController controller;

    public DroneModelBootstrapper() {
        this.controller = new RegisterDroneModelController(
                AuthzRegistry.authorizationService(),
                PersistenceContext.repositories().droneModels()
        );
    }

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Drone Models...");

        Map<Double, Double> profile1 = new LinkedHashMap<>();
        profile1.put(5.0,  0.0);
        profile1.put(7.0,  0.3);
        profile1.put(10.0, 0.5);
        profile1.put(15.0, 0.8);
        profile1.put(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);

        // Heavy‐lift profile
        Map<Double, Double> profile2 = new LinkedHashMap<>();
        profile2.put(8.0,  0.0);
        profile2.put(12.0, 0.4);
        profile2.put(18.0, 0.7);
        profile2.put(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);


        // Supported scripting languages
        Set<String> commonLangs   = Set.of("Python", "Lua");
        Set<String> advancedLangs = Set.of("Python", "Lua", "C++");

        registerModel("SkyScan-V1",       "AeroDynamics",      commonLangs,   profile1, 200);
        registerModel("CargoLifter-X",    "HeavyDrone Inc.",   advancedLangs, profile2, 350);
        registerModel("AgriBot",          "FarmTech Solutions",Set.of("Python"), profile1, 500);

        LOGGER.info("Drone Model bootstrapping complete.");
        return true;
    }

    private Optional<DroneModelDTO> registerModel(
            final String modelName,
            final String manufacturer,
            final Set<String> supportedLanguages,
            final Map<Double, Double> windToleranceProfile,
            final int maintenanceThresholdMinutes
    ) {
        try {
            LOGGER.debug("Registering Drone Model {} by {}", modelName, manufacturer);

            DroneModelDTO dto = new DroneModelDTO(
                    modelName,
                    manufacturer,
                    supportedLanguages,
                    windToleranceProfile,
                    maintenanceThresholdMinutes
            );
            DroneModelDTO created = controller.registerDroneModel(dto);

            LOGGER.info("Successfully registered Drone Model: {}", modelName);
            return Optional.of(created);

        } catch (final IntegrityViolationException
                       | ConcurrencyException
                       | TransactionSystemException e) {
            LOGGER.warn("Assuming Drone Model {} already exists ({}: {})",
                    modelName, e.getClass().getSimpleName(), e.getMessage());
            LOGGER.trace(e);
            return Optional.empty();
        } catch (final IllegalArgumentException e) {
            LOGGER.error("Failed to register {}: {} ({}).",
                    modelName,
                    e.getMessage(),
                    e.getClass().getSimpleName());
            LOGGER.trace(e);
            return Optional.empty();
        }
    }
}