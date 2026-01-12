package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.dronemanagement.domain.UsageLog;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ListDronesNeedingPreventiveMaintenanceController {
    private final AuthorizationService authz;
    private final DroneRepository droneRepository;
    private final MaintenanceTypeRepository maintenanceTypeRepository;

    public ListDronesNeedingPreventiveMaintenanceController(final AuthorizationService authz,
                                                            final DroneRepository droneRepository,
                                                            final MaintenanceTypeRepository maintenanceTypeRepository) {
        this.authz = authz;
        this.droneRepository = droneRepository;
        this.maintenanceTypeRepository = maintenanceTypeRepository;
    }

    public List<Drone> listDronesNeedingPreventiveMaintenance(LocalDate date) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.DRONE_TECH);

        List<Drone> result = new ArrayList<>();

        for (Drone drone : droneRepository.findAll()) {
            int usageSinceReset = calculateUsageSinceReset(drone, date);

            if (usageSinceReset >= drone.model().getMaintenanceThreshold()) {
                result.add(drone);
            }
        }

        return result;
    }

    private int calculateUsageSinceReset(Drone drone, LocalDate date) {
        LocalDateTime lastResetDate = null;

        for (RecordMaintenance record : drone.getRecordHistory()) {
            Optional<MaintenanceType> optionalMaintenanceType = maintenanceTypeRepository.findById(record.maintenanceTypeId().toString());
            if(optionalMaintenanceType.isEmpty()){
                throw new IllegalArgumentException("Maintenance Type with Id " + record.maintenanceTypeId().toString() + " not found.");
            }
            MaintenanceType maintenanceType = optionalMaintenanceType.get();

            if (maintenanceType.getResetsUsageTime()) {

                LocalDateTime recordDate = record.recordedAt();
                if (!recordDate.toLocalDate().isAfter(date)) {
                    if (lastResetDate == null || recordDate.isAfter(lastResetDate)) {
                        lastResetDate = recordDate;
                    }
                }
            }
        }

        if (lastResetDate == null) {
            lastResetDate = LocalDateTime.MIN;
        }

        int totalUsage = 0;

        for (UsageLog log : drone.getUsageLogs()) {
            LocalDateTime logDate = log.recordedAt();
            if (!logDate.toLocalDate().isAfter(date) && !logDate.isBefore(lastResetDate)) {
                totalUsage += log.sessionUsageTimeMinutes();
            }
        }

        return totalUsage;
    }
}
