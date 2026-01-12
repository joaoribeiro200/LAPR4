package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ListMaintenanceHistoryController {
    private final AuthorizationService authz;
    private final DroneRepository droneRepository;

    public ListMaintenanceHistoryController(final AuthorizationService authz, final DroneRepository droneRepository) {
        this.authz = authz;
        this.droneRepository = droneRepository;
    }

    List<RecordMaintenance> returnList = new ArrayList<>();

    public List<RecordMaintenance> listMaintenanceRecordsBetweenDates(final String serialNumberValue, final LocalDate startDate, final LocalDate endDate){

        Optional<Drone> optionalDrone = droneRepository.findBySerialNumber(serialNumberValue);
        if (optionalDrone.isEmpty()) {
            throw new IllegalArgumentException("Drone with serial number " + serialNumberValue + " not found.");
        }
        Drone drone = optionalDrone.get();

        List<RecordMaintenance> maintenanceHistory = drone.getRecordHistory();

        for(RecordMaintenance record : maintenanceHistory){
            if(record.recordedAt().toLocalDate().isAfter(startDate) && record.recordedAt().toLocalDate().isBefore(endDate)){
                returnList.add(record);
            }
        }
        return returnList;
    }

    public List<RecordMaintenance> listAllMaintenanceRecords(final String serialNumberValue){

        Optional<Drone> optionalDrone = droneRepository.findBySerialNumber(serialNumberValue);
        if (optionalDrone.isEmpty()) {
            throw new IllegalArgumentException("Drone with serial number " + serialNumberValue + " not found.");
        }
        Drone drone = optionalDrone.get();

        return drone.getRecordHistory();
    }

    public Iterable<Drone> listAllDrones() {
        return droneRepository.findAll();
    }
}
