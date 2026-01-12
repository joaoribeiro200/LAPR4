package com.shodrone.bootstrapers.demo;

import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MaintenanceTypeBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(MaintenanceTypeBootstrapper.class);
    private final MaintenanceTypeRepository repo = PersistenceContext.repositories().maintenanceTypes();

    public static final String MT_ROUTINE = "MT_ROUTINE";
    public static final String MT_OVERHAUL = "MT_OVERHAUL";
    public static final String MT_BATTERY_SWAP = "MT_BATSWAP";


    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Maintenance Types...");
        //
        addMaintenanceType(MT_ROUTINE, "Routine Checkup and Cleaning", false);
        addMaintenanceType(MT_OVERHAUL, "Full Component Overhaul", true);
        addMaintenanceType(MT_BATTERY_SWAP, "Battery Swap", false);
        LOGGER.info("Maintenance Type bootstrapping complete.");
        return true;
    }

    private void addMaintenanceType(String typeName, String description, boolean resetsUsageTime) {
        try {
            MaintenanceType type = new MaintenanceType(typeName, description, resetsUsageTime);
            repo.save(type);
            LOGGER.info("-> Added Maintenance Type {}", typeName);
        } catch (final IntegrityViolationException | ConcurrencyException e) {
            LOGGER.warn("Assuming Maintenance Type {} already exists ({})", typeName, e.getMessage());
        }
    }
}
