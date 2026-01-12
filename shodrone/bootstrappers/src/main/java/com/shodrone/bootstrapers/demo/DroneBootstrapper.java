package com.shodrone.bootstrapers.demo;

import com.shodrone.dronemanagement.application.AddDroneToInvetoryController;
import com.shodrone.dronemanagement.dto.DroneDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

import java.util.Optional;

public class DroneBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(DroneBootstrapper.class);

    private final AddDroneToInvetoryController controller;

    public DroneBootstrapper() {
        this.controller = new AddDroneToInvetoryController(
                AuthzRegistry.authorizationService(),
                PersistenceContext.repositories().droneModels(),
                PersistenceContext.repositories().drones()
        );
    }

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Drones into Inventory...");

        addDrone("SN1001", "SkyScan-V1");
        addDrone("SN1002", "SkyScan-V1");
        addDrone("SN2001", "CargoLifter-X");
        addDrone("SN3001", "AgriBot");

        LOGGER.info("Drone inventory bootstrapping complete.");
        return true;
    }

    private Optional<DroneDTO> addDrone(final String serialNumber, final String modelName) {
        try {
            LOGGER.debug("Adding drone {} of model {}", serialNumber, modelName);
            // create a minimal DTO for input
            final DroneDTO dto = new DroneDTO(serialNumber, modelName, "ACTIVATED", 0);
            final DroneDTO created = controller.addDroneToInventory(dto);
            LOGGER.info("-> Added drone {} (id={})", serialNumber, created.getId());
            return Optional.of(created);

        } catch (final IntegrityViolationException
                       | ConcurrencyException
                       | TransactionSystemException e) {
            LOGGER.warn("Assuming drone {} already exists ({}: {})",
                    serialNumber, e.getClass().getSimpleName(), e.getMessage());
            return Optional.empty();
        } catch (final IllegalArgumentException e) {
            LOGGER.error("Failed to add drone {}: {}",
                    serialNumber, e.getMessage());
            return Optional.empty();
        }
    }
}