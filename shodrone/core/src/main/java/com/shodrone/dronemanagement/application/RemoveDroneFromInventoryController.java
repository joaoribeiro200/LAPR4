package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.SerialNumber;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Optional;

public class RemoveDroneFromInventoryController {

    private final DroneRepository repo = PersistenceContext.repositories().drones();
    private final ListDroneService service;

    public RemoveDroneFromInventoryController(AuthorizationService authz, DroneRepository repo) {
        this.service = new ListDroneService(authz, repo);
    }

    /**
     * @return all drones in inventory
     */
    public Iterable<Drone> listAllDrones() {
        return repo.findAll();
    }

    /**
     * Remove the drone with given serial number. Throws if not found.
     */
    public void removeDrone(final SerialNumber sn) {
        Optional<Drone> opt = repo.findBySerialNumber(sn.serialNumber());
        Drone d = opt.orElseThrow(() ->
                new IllegalArgumentException("No drone found with serial: " + sn));
        repo.delete(d);
    }
}