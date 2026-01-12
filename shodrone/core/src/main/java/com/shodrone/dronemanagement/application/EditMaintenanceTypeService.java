package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class EditMaintenanceTypeService {
    private final AuthorizationService authz;
    private final MaintenanceTypeRepository maintenanceTypeRepository;
    private final DroneRepository droneRepository;

    public EditMaintenanceTypeService(AuthorizationService authz,
                                      MaintenanceTypeRepository maintenanceTypeRepository,
                                      DroneRepository droneRepository) {
        this.authz = authz;
        this.maintenanceTypeRepository = maintenanceTypeRepository;
        this.droneRepository = droneRepository;
    }

    public boolean canEditMaintenanceType(Long maintenanceTypeId) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);

        // Check if maintenance type exists
        MaintenanceType maintenanceType = maintenanceTypeRepository.findById(String.valueOf(maintenanceTypeId))
                .orElseThrow(() -> new IllegalArgumentException("Maintenance type not found"));

        // Check if any drone has this maintenance type in its records
        for (Drone drone : droneRepository.findAll()) {
            for (RecordMaintenance record : drone.getRecordHistory()) {
                if (record.maintenanceTypeId().equals(maintenanceTypeId)) {
                    return false;
                }
            }
        }
        return true;
    }

    public MaintenanceType editMaintenanceType(Long maintenanceTypeId,
                                               String newName,
                                               String newDescription,
                                               Boolean newResetsUsageTime) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);

        if (!canEditMaintenanceType(maintenanceTypeId)) {
            throw new IllegalStateException("Cannot edit maintenance type that has associated records");
        }

        MaintenanceType maintenanceType = maintenanceTypeRepository.findById(String.valueOf(maintenanceTypeId))
                .orElseThrow(() -> new IllegalArgumentException("Maintenance type not found"));

        // Update the maintenance type
        if (newName != null) {
            maintenanceType.changeName(newName);
        }
        if (newDescription != null) {
            maintenanceType.changeDescription(newDescription);
        }
        if (newResetsUsageTime != null) {
            maintenanceType.changeResetsUsageTime(newResetsUsageTime);
        }

        return maintenanceTypeRepository.save(maintenanceType);
    }

    public void deleteMaintenanceType(Long maintenanceTypeId) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);

        if (!canEditMaintenanceType(maintenanceTypeId)) {
            throw new IllegalStateException("Cannot delete maintenance type that has associated records");
        }

        MaintenanceType maintenanceType = maintenanceTypeRepository.findById(String.valueOf(maintenanceTypeId))
                .orElseThrow(() -> new IllegalArgumentException("Maintenance type not found"));

        maintenanceTypeRepository.delete(maintenanceType);
    }
}