package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.domain.UsageLog;
import com.shodrone.dronemanagement.dto.UsageLogDTO;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecordDroneUsageController {
    private final DroneRepository droneRepository;
    private final AuthorizationService authz;

    public RecordDroneUsageController (final DroneRepository droneRepository, final AuthorizationService authz){
        this.droneRepository = droneRepository;
        this.authz = authz;
    }

    public UsageLogDTO recordDroneUsage(String serialNumberValue, int minutesUsed, String logDescription) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);

        Optional<Drone> optionalDrone = droneRepository.findBySerialNumber(serialNumberValue);

        if (optionalDrone.isEmpty()) {
            throw new IllegalArgumentException("Drone with serial number " + serialNumberValue + " not found.");
        }

        Drone drone = optionalDrone.get();

        try {
            UsageLog newLog = drone.recordUsage(minutesUsed, logDescription);

            this.droneRepository.save(drone);

            return new UsageLogDTO(
                    newLog.identity(),
                    newLog.drone().identity(),
                    newLog.recordedAt(),
                    newLog.sessionUsageTimeMinutes(),
                    newLog.description()
            );

        } catch (Exception e) {
            throw new RuntimeException("An unexpected error occurred while recording drone usage.", e);

        }
    }

    public Iterable<Drone> listAllActiveDrones() {
        List<Drone> returnList = new ArrayList<>();
        for(Drone drone : droneRepository.findAll()){
            if(drone.status() == DroneStatus.ACTIVATED){
                returnList.add(drone);
            }
        }
        return returnList;
    }

    public Optional<Drone> findBySerialNumber(String serialNumber){
        return droneRepository.findBySerialNumber(serialNumber);
    }

    public Iterable<UsageLog> getUsageLogsForDrone(String serialNumberValue){
        Optional<Drone> optionalDrone = droneRepository.findBySerialNumber(serialNumberValue);
        if (optionalDrone.isEmpty()) {
            throw new IllegalArgumentException("Drone with serial number " + serialNumberValue + " not found.");
        }
        Drone drone = optionalDrone.get();

        return drone.getUsageLogs();
    }
}