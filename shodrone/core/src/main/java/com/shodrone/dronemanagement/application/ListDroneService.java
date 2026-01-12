package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class ListDroneService {
    private final AuthorizationService authz;
    private final DroneRepository repository;

    public ListDroneService(final AuthorizationService authz, final DroneRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }
    public Iterable<Drone> listAllDrones() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return this.repository.findAll();
    }

    public Iterable<Drone> listDronesByModel(final String modelName) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return this.repository.findByModelName(modelName);
    }

    public Iterable<Drone> listDronesByStatus(final DroneStatus status) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return this.repository.findByStatus(status);
    }
}
