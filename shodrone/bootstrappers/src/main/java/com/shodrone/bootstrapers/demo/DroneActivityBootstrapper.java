package com.shodrone.bootstrapers.demo;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.Optional;

public class DroneActivityBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(DroneActivityBootstrapper.class);

    private final DroneRepository droneRepo = PersistenceContext.repositories().drones();
    private final MaintenanceTypeRepository maintenanceTypeRepo = PersistenceContext.repositories().maintenanceTypes();
    private final UserRepository userRepo = PersistenceContext.repositories().users();

    private final LocalDateTime QUERY_DATE_CONTEXT = LocalDateTime.of(2025, Month.MARCH, 11, 10, 0, 0);

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Drone Activities (Usage Logs and Maintenance Records)...");

        Username techUsername = Username.valueOf("dronetech");
        Optional<SystemUser> droneTechUserOpt = userRepo.ofIdentity(techUsername);

        if (droneTechUserOpt.isEmpty()) {
            LOGGER.error("Drone Tech user '{}' not found. Cannot bootstrap drone activities. Ensure DemoUsersBootstrapper runs first and creates this user.", techUsername);
            return false;
        }
        SystemUser droneTechUser = droneTechUserOpt.get();

        Optional<MaintenanceType> overhaulTypeOpt = maintenanceTypeRepo.findByName(MaintenanceTypeBootstrapper.MT_OVERHAUL);
        Optional<MaintenanceType> routineTypeOpt = maintenanceTypeRepo.findByName(MaintenanceTypeBootstrapper.MT_ROUTINE);

        if (overhaulTypeOpt.isEmpty() || routineTypeOpt.isEmpty()) {
            LOGGER.error("Required Maintenance Types (Overhaul or Routine) not found by name. Check MaintenanceTypeBootstrapper and names used. Cannot bootstrap drone activities.");
            return false;
        }
        MaintenanceType overhaulType = overhaulTypeOpt.get();
        MaintenanceType routineType = routineTypeOpt.get();

        Drone droneSN1001 = droneRepo.findBySerialNumber("SN1001").orElse(null);
        if (droneSN1001 != null) {
            droneSN1001.recordUsage(150, "Delivery flight A", QUERY_DATE_CONTEXT.minusDays(5));
            droneSN1001.recordUsage(200, "Survey flight B", QUERY_DATE_CONTEXT.minusDays(3));
            droneRepo.save(droneSN1001);
            LOGGER.info("Activity for {}: Expected to need maintenance.", droneSN1001.serialNumber().toString());
        }

        Drone droneSN1002 = droneRepo.findBySerialNumber("SN1002").orElse(null);
        if (droneSN1002 != null) {
            droneSN1002.recordUsage(80, "Old flight 1", QUERY_DATE_CONTEXT.minusDays(15));
            droneSN1002.recordUsage(80, "Old flight 2", QUERY_DATE_CONTEXT.minusDays(12));
            droneSN1002.recordMaintenance(overhaulType.identity(), "Full overhaul after heavy use", droneTechUser, QUERY_DATE_CONTEXT.minusDays(7));
            droneSN1002.recordUsage(50, "Flight after overhaul", QUERY_DATE_CONTEXT.minusDays(2));
            droneRepo.save(droneSN1002);
            LOGGER.info("Activity for {}: Expected NOT to need maintenance (recent overhaul).", droneSN1002.serialNumber().toString());
        }

        Drone droneSN2001 = droneRepo.findBySerialNumber("SN2001").orElse(null);
        if (droneSN2001 != null) {
            droneSN2001.recordUsage(150, "Long cargo delivery", QUERY_DATE_CONTEXT.minusDays(1));
            droneRepo.save(droneSN2001);
            LOGGER.info("Activity for {}: Expected NOT to need maintenance (low usage).", droneSN2001.serialNumber().toString());
        }

        Drone droneSN3001 = droneRepo.findBySerialNumber("SN3001").orElse(null);
        if (droneSN3001 != null) {
            droneSN3001.recordUsage(100, "Field scan part 1", QUERY_DATE_CONTEXT.minusDays(10));
            droneSN3001.recordMaintenance(routineType.identity(), "Routine check", droneTechUser, QUERY_DATE_CONTEXT.minusDays(8));
            droneSN3001.recordUsage(90, "Field scan part 2", QUERY_DATE_CONTEXT.minusDays(4));
            droneSN3001.recordUsage(50, "Future flight scheduled", QUERY_DATE_CONTEXT.plusDays(2));
            droneRepo.save(droneSN3001);
            LOGGER.info("Activity for {}: Expected NOT to need maintenance.", droneSN3001.serialNumber().toString());
        }

        LOGGER.info("Drone Activity bootstrapping complete.");
        return true;
    }
}