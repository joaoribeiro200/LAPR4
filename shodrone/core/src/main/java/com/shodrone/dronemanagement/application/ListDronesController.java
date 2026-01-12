package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.dto.DroneDTO;
import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.application.ListDroneService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import com.shodrone.infrastructure.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.List;

public class ListDronesController {

    private final ListDroneService service;

    public ListDronesController() {
        // supply the shared authz and the JPA repository
        this.service = new ListDroneService(
                AuthzRegistry.authorizationService(),
                PersistenceContext.repositories().drones()
        );
    }

    /**
     * @return all drones users are authorized to see
     */
    public List<DroneDTO> allDrones() {
        final List<DroneDTO> dtos = new ArrayList<>();
        service.listAllDrones().forEach((Drone model) ->
                dtos.add(model.toDTO())
        );

        return dtos;
    }

    public List<DroneDTO> findDronesByStatus(DroneStatus status) {
        final List<DroneDTO> dtos = new ArrayList<>();
        service.listDronesByStatus(status).forEach((Drone drone) -> {
            dtos.add(drone.toDTO());
        });

        return dtos;
    }

    public List<DroneDTO> findDronesByModelName(String modelName) {
        final List<DroneDTO> dtos = new ArrayList<>();
        service.listDronesByModel(modelName).forEach((Drone drone) -> {
            dtos.add(drone.toDTO());
        });
        return dtos;
    }
}