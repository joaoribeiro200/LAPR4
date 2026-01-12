package com.shodrone.dronemanagement.application;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.dronemanagement.dto.RecordMaintenanceDTO;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Optional;

public class AddMaintenanceRecordController {
    private final DroneRepository droneRepository;
    private final AuthorizationService authz;
    private final MaintenanceTypeRepository maintenanceTypeRepository;

    public AddMaintenanceRecordController(final DroneRepository droneRepository, final MaintenanceTypeRepository maintenanceTypeRepository, final AuthorizationService authz) {
        this.droneRepository = droneRepository;
        this.maintenanceTypeRepository = maintenanceTypeRepository;
        this.authz = authz;
    }

    public RecordMaintenanceDTO addRecordToDrone(final String serialNumberValue, final String maintenanceTypeValue, final String description) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
        SystemUser actualUser = authz.session().get().authenticatedUser();

        Optional<Drone> optionalDrone = droneRepository.findBySerialNumber(serialNumberValue);
        if (optionalDrone.isEmpty()) {
            throw new IllegalArgumentException("Drone with serial number " + serialNumberValue + " not found.");
        }

        Optional<MaintenanceType> optionalMaintenanceType = maintenanceTypeRepository.findById(maintenanceTypeValue);
        if (optionalMaintenanceType.isEmpty()) {
            throw new IllegalArgumentException("Maintenance Type with Id " + maintenanceTypeValue + " not found.");
        }

        Drone drone = optionalDrone.get();
        MaintenanceType maintenanceType = optionalMaintenanceType.get();
        Long maintenanceTypeId = Long.valueOf(maintenanceTypeValue);
        try {
            RecordMaintenance newRecord = drone.recordMaintenance(maintenanceTypeId, description, actualUser);

            if(maintenanceType.getResetsUsageTime() == true){
                if(drone.status() == DroneStatus.NEEDS_MAINTENANCE){
                    drone.activate();
                }
                drone.resetCurrentUsageTime();
            }

            this.droneRepository.save(drone);

            return new RecordMaintenanceDTO(
                    newRecord.identity(),
                    newRecord.drone().identity(),
                    newRecord.maintenanceTypeId(),
                    newRecord.drone().currentUsageTime(),
                    newRecord.recordedAt(),
                    newRecord.description(),
                    newRecord.user().username().toString()

            );

        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occurred while recording drone maintenance.", e);

        }
    }

    public Iterable<Drone> listAllDrones() {
        return droneRepository.findAll();
    }

    public Iterable<MaintenanceType> listAllMaintenanceTypes(){
        return maintenanceTypeRepository.findAll();
    }
}
